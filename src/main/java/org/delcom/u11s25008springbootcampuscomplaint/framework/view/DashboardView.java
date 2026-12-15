package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStats;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AdminOnly;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

/** Dashboard statistik untuk admin, termasuk ringkasan tren oleh AI. */
@Route(value = "dashboard", layout = MainLayout.class)
@PageTitle("Dashboard | Pengaduan Fasilitas Kampus")
public class DashboardView extends VerticalLayout implements AdminOnly {

    public DashboardView(ComplaintUseCase complaints, AiAssistantUseCase ai) {
        User user = AuthSession.current();
        add(new H2("Dashboard"));
        try {
            ComplaintStats stats = complaints.stats(user);

            HorizontalLayout cards = new HorizontalLayout(card("Total", stats.total()));
            for (ComplaintStatus s : ComplaintStatus.values()) {
                cards.add(card(s.getLabel(), stats.byStatus().get(s)));
            }
            cards.setWidthFull();
            cards.getStyle().set("flex-wrap", "wrap");

            Grid<Map.Entry<String, Long>> byCategory = grid(
                    stats.byCategory().entrySet().stream()
                            .map(e -> Map.entry(e.getKey().getLabel(), e.getValue())).toList(), "Kategori");
            Grid<Map.Entry<String, Long>> byBuilding = grid(
                    stats.byBuilding().entrySet().stream().toList(), "Gedung");

            HorizontalLayout tables = new HorizontalLayout(
                    new VerticalLayout(new H3("Per kategori"), byCategory),
                    new VerticalLayout(new H3("Per gedung"), byBuilding));
            tables.setWidthFull();

            TextArea trend = new TextArea("Ringkasan tren (AI)");
            trend.setReadOnly(true);
            trend.setWidthFull();
            trend.setMinHeight("160px");
            ProgressBar progress = AiTask.newBar();
            Button summarize = new Button("Ringkas tren dengan AI", VaadinIcon.MAGIC.create());
            summarize.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            summarize.addClickListener(e -> {
                List<Complaint> all = complaints.list(user, null, null, null);
                AiTask.run(progress, () -> ai.summarizeTrends(user, all), text -> {
                    trend.setValue(text);
                    Notifier.success("Ringkasan dibuat oleh " + ai.providerName());
                });
            });

            add(cards, tables, summarize, progress, trend);
        } catch (DomainException ex) {
            Notifier.error(ex.getMessage());
        }
    }

    private Div card(String label, long value) {
        Div number = new Div(String.valueOf(value));
        number.addClassName("stat-number");
        Div text = new Div(label);
        text.addClassName("stat-label");
        Div card = new Div(number, text);
        card.addClassName("stat-card");
        return card;
    }

    private Grid<Map.Entry<String, Long>> grid(List<Map.Entry<String, Long>> rows, String header) {
        Grid<Map.Entry<String, Long>> g = new Grid<>();
        g.addColumn(Map.Entry::getKey).setHeader(header);
        g.addColumn(Map.Entry::getValue).setHeader("Jumlah");
        g.setItems(rows);
        g.setAllRowsVisible(true);
        return g;
    }
}
