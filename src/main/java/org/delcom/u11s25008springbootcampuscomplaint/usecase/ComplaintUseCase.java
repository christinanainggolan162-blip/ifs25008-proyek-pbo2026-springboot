package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStats;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Reply;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.SortOption;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.EntityNotFoundException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IComplaintRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IReplyRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IStatusHistoryRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.repository.IUserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** Logika bisnis pengaduan. Tidak ada komponen Vaadin / System.out di sini. */
public class ComplaintUseCase {

    private final IComplaintRepository complaints;
    private final IStatusHistoryRepository histories;
    private final IReplyRepository replies;
    private final IUserRepository users;

    public ComplaintUseCase(IComplaintRepository complaints, IStatusHistoryRepository histories,
                            IReplyRepository replies, IUserRepository users) {
        this.complaints = complaints;
        this.histories = histories;
        this.replies = replies;
        this.users = users;
    }

    public Complaint create(User actor, String title, String description, String building, String room,
                            Category category, Urgency urgency, String photoPath) throws DomainException {
        Complaint c = Complaint.create(actor.getId(), title, description, building, room,
                category, urgency, photoPath);
        Complaint saved = complaints.save(c);
        histories.save(new StatusHistory(0, saved.getId(), null, ComplaintStatus.BARU, LocalDateTime.now()));
        return saved;
    }

    /** Admin melihat semua pengaduan; USER hanya miliknya sendiri. */
    public List<Complaint> list(User actor, String query, ComplaintStatus statusFilter, SortOption sort) {
        List<Complaint> base = actor.isAdmin() ? complaints.findAll() : complaints.findByUserId(actor.getId());
        SortOption option = sort == null ? SortOption.NEWEST : sort;
        return base.stream()
                .filter(c -> c.matches(query))
                .filter(c -> statusFilter == null || c.getStatus() == statusFilter)
                .sorted(option.getComparator())
                .toList();
    }

    public Complaint get(User actor, int id) throws DomainException {
        Complaint c = complaints.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengaduan", id));
        if (!actor.isAdmin() && !c.isOwnedBy(actor.getId())) {
            throw new AccessDeniedException("Anda tidak berhak mengakses pengaduan ini");
        }
        return c;
    }

    /**
     * Mengubah isi pengaduan. USER hanya boleh mengubah miliknya sendiri selama status masih BARU;
     * ADMIN boleh kapan saja. newPhotoPath null berarti foto lama dipertahankan.
     */
    public Complaint update(User actor, int id, String title, String description, String building, String room,
                            Category category, Urgency urgency, String newPhotoPath) throws DomainException {
        Complaint c = get(actor, id);
        if (!actor.isAdmin() && c.getStatus() != ComplaintStatus.BARU) {
            throw new ValidationException("Pengaduan yang sudah diproses tidak dapat diubah");
        }
        return complaints.save(c.revise(title, description, building, room, category, urgency, newPhotoPath));
    }

    /** Menyimpan draf hasil Generate AI (setelah pengguna menekan Terapkan pada preview). */
    public List<Complaint> applyDrafts(User actor, List<ComplaintDraft> drafts) throws DomainException {
        if (drafts == null || drafts.isEmpty()) {
            throw new ValidationException("Tidak ada draf untuk diterapkan");
        }
        List<Complaint> saved = new ArrayList<>();
        for (ComplaintDraft d : drafts) {
            saved.add(create(actor, d.title(), d.description(), d.building(), d.room(),
                    d.category(), d.urgency(), null));
        }
        return saved;
    }

    /** Admin: melihat pengaduan milik satu pengguna (read-only), terbaru di atas. */
    public List<Complaint> listByUser(User actor, int userId) throws DomainException {
        requireAdmin(actor, "Hanya admin yang boleh melihat pengaduan pengguna lain");
        users.findById(userId).orElseThrow(() -> new EntityNotFoundException("Pengguna", userId));
        return complaints.findByUserId(userId).stream()
                .sorted(SortOption.NEWEST.getComparator())
                .toList();
    }

    /** Mengisi contoh data bila belum ada pengaduan sama sekali (idempoten). */
    public int seedSamples(User owner) throws DomainException {
        if (!complaints.findAll().isEmpty()) {
            return 0;
        }
        create(owner, "AC ruang kelas tidak dingin", "AC di ruang kelas sudah dua hari tidak dingin, hanya mengeluarkan angin.",
                "Gedung 7", "R201", Category.AC, Urgency.SEDANG, null);
        create(owner, "Wi-Fi laboratorium sering putus", "Koneksi Wi-Fi di laboratorium jaringan putus-nyambung saat praktikum.",
                "Gedung 9", "Lab Jaringan", Category.JARINGAN, Urgency.SEDANG, null);
        create(owner, "Lampu koridor lantai 2 mati", "Dua lampu koridor lantai 2 mati sehingga area gelap saat malam.",
                "Gedung 7", "Koridor Lantai 2", Category.LISTRIK, Urgency.RENDAH, null);
        create(owner, "Kran toilet bocor", "Kran wastafel toilet lantai 1 bocor terus dan lantai licin.",
                "Gedung 3", "Toilet Lantai 1", Category.AIR, Urgency.SEDANG, null);
        create(owner, "Stop kontak korsleting", "Stop kontak dekat meja baca mengeluarkan percikan api saat dipakai mengisi daya.",
                "Perpustakaan", "Lantai 1", Category.LISTRIK, Urgency.TINGGI, null);
        return 5;
    }

    public void delete(User actor, int id) throws DomainException {
        Complaint c = get(actor, id);
        if (!actor.isAdmin()
                && c.getStatus() != ComplaintStatus.BARU && c.getStatus() != ComplaintStatus.DITINJAU) {
            throw new ValidationException("Pengaduan yang sudah diproses tidak dapat dihapus");
        }
        histories.deleteByComplaintId(id);
        replies.deleteByComplaintId(id);
        complaints.deleteById(id);
    }

    public Complaint changeStatus(User actor, int id, ComplaintStatus next) throws DomainException {
        requireAdmin(actor, "Hanya admin yang boleh mengubah status");
        Complaint c = get(actor, id);
        ComplaintStatus before = c.getStatus();
        c.changeStatus(next);
        Complaint saved = complaints.save(c);
        histories.save(new StatusHistory(0, id, before, next, LocalDateTime.now()));
        return saved;
    }

    public Reply addReply(User actor, int id, String message) throws DomainException {
        requireAdmin(actor, "Hanya admin yang boleh membalas pengaduan");
        get(actor, id);
        if (message == null || message.isBlank()) {
            throw new ValidationException("Balasan tidak boleh kosong");
        }
        return replies.save(new Reply(0, id, actor.getId(), message.trim(), LocalDateTime.now()));
    }

    public List<StatusHistory> history(User actor, int id) throws DomainException {
        get(actor, id);
        return histories.findByComplaintId(id);
    }

    public List<Reply> replies(User actor, int id) throws DomainException {
        get(actor, id);
        return replies.findByComplaintId(id);
    }

    public String reporterName(int userId) {
        return users.findById(userId).map(User::getName).orElse("(tidak diketahui)");
    }

    /** Statistik seluruh pengaduan (khusus admin, untuk dashboard). */
    public ComplaintStats stats(User actor) throws AccessDeniedException {
        if (!actor.isAdmin()) {
            throw new AccessDeniedException("Hanya admin yang boleh melihat statistik");
        }
        return buildStats(complaints.findAll());
    }

    /** Ringkasan kartu: ADMIN untuk semua pengaduan, USER hanya miliknya sendiri. */
    public ComplaintStats summary(User actor) {
        return buildStats(actor.isAdmin() ? complaints.findAll() : complaints.findByUserId(actor.getId()));
    }

    private static ComplaintStats buildStats(List<Complaint> all) {
        Map<ComplaintStatus, Long> byStatus = new EnumMap<>(ComplaintStatus.class);
        for (ComplaintStatus s : ComplaintStatus.values()) {
            byStatus.put(s, 0L);
        }
        Map<Category, Long> byCategory = new EnumMap<>(Category.class);
        for (Category cat : Category.values()) {
            byCategory.put(cat, 0L);
        }
        all.forEach(c -> {
            byStatus.merge(c.getStatus(), 1L, Long::sum);
            byCategory.merge(c.getCategory(), 1L, Long::sum);
        });
        Map<String, Long> byBuilding = all.stream()
                .collect(Collectors.groupingBy(Complaint::getBuilding, TreeMap::new, Collectors.counting()));
        long urgentOpen = all.stream()
                .filter(c -> c.getUrgency() == Urgency.TINGGI && !c.getStatus().isFinal())
                .count();
        return new ComplaintStats(all.size(), byStatus, byCategory, byBuilding, urgentOpen);
    }

    private void requireAdmin(User actor, String message) throws AccessDeniedException {
        if (actor == null || !actor.isAdmin()) {
            throw new AccessDeniedException(message);
        }
    }
}
