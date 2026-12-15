package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;

import java.util.ArrayList;
import java.util.List;

/** Generate AI: prompt -> ProgressBar (async) -> preview draf -> Terapkan (simpan sebagai pengaduan). */
public class GenerateAiDialog extends Dialog {

    private List<ComplaintDraft> drafts = new ArrayList<>();

    public GenerateAiDialog(User actor, AiAssistantUseCase ai, ComplaintUseCase complaints, Runnable onSaved) {
        setHeaderTitle("Generate Pengaduan dengan AI");
        setWidth("820px");

        TextArea prompt = new TextArea("Ceritakan masalahnya");
        prompt.setWidthFull();
        prompt.setMinHeight("110px");
        prompt.setMaxLength(AiAssistantUseCase.MAX_PROMPT);
        prompt.setPlaceholder("Contoh: AC di Gedung 7 R201 mati sejak kemarin. Ada genangan air di koridor Gedung 3.");

        ProgressBar progress = AiTask.newBar();

        Grid<ComplaintDraft> preview = new Grid<>();
        preview.addColumn(ComplaintDraft::title).setHeader("Judul").setFlexGrow(2);
        preview.addColumn(ComplaintDraft::building).setHeader("Gedung").setAutoWidth(true);
        preview.addColumn(d -> d.room() == null ? "-" : d.room()).setHeader("Ruangan").setAutoWidth(true);
        preview.addColumn(d -> d.category().getLabel()).setHeader("Kategori").setAutoWidth(true);
        preview.addColumn(d -> d.urgency().getLabel()).setHeader("Urgensi").setAutoWidth(true);
        preview.setAllRowsVisible(true);
        preview.setVisible(false);

        Button apply = new Button("Terapkan (simpan)", VaadinIcon.CHECK.create());
        apply.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        apply.setEnabled(false);
        apply.addClickListener(e -> {
            try {
                int count = complaints.applyDrafts(actor, drafts).size();
                Notifier.success(count + " pengaduan disimpan");
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });

        Button generate = new Button("Generate", VaadinIcon.MAGIC.create());
        generate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generate.addClickListener(e -> {
            apply.setEnabled(false);
            preview.setVisible(false);
            AiTask.run(progress, () -> ai.generateDrafts(actor, prompt.getValue()), result -> {
                drafts = result;
                preview.setItems(result);
                preview.setVisible(true);
                apply.setEnabled(true);
                Notifier.success("Draf dibuat oleh " + ai.providerName() + ". Periksa preview, lalu tekan Terapkan.");
            });
        });

        add(prompt, generate, progress, new Span("Preview (belum disimpan):"), preview);
        getFooter().add(new Button("Batal", e -> close()), apply);
    }
}
