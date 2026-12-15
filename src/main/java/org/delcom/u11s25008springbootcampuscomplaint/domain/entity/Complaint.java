package org.delcom.u11s25008springbootcampuscomplaint.domain.entity;

import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;

import java.time.LocalDateTime;
import java.util.Locale;

/** Entity inti: satu pengaduan fasilitas kampus. Bebas dari urusan UI dan penyimpanan. */
public class Complaint {

    public static final int MAX_TITLE = 150;
    public static final int MAX_BUILDING = 100;
    public static final int MAX_ROOM = 100;

    private final int id;
    private final int userId;
    private final String title;
    private final String description;
    private final String building;
    private final String room;
    private final Category category;
    private final Urgency urgency;
    private ComplaintStatus status;
    private final String photoPath;
    private final LocalDateTime createdAt;

    public Complaint(int id, int userId, String title, String description, String building, String room,
                     Category category, Urgency urgency, ComplaintStatus status,
                     String photoPath, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.building = building;
        this.room = room;
        this.category = category;
        this.urgency = urgency;
        this.status = status;
        this.photoPath = photoPath;
        this.createdAt = createdAt;
    }

    /** Factory yang memvalidasi aturan bisnis. Status awal selalu BARU. */
    public static Complaint create(int userId, String title, String description, String building, String room,
                                   Category category, Urgency urgency, String photoPath)
            throws ValidationException {
        validate(title, description, building, room, category, urgency);
        return new Complaint(0, userId, title.trim(), description.trim(), building.trim(),
                Texts.isBlank(room) ? null : room.trim(), category, urgency,
                ComplaintStatus.BARU, photoPath, LocalDateTime.now());
    }

    /**
     * Membuat salinan dengan isi baru (id, pemilik, status, dan waktu dibuat tetap).
     * newPhotoPath null berarti foto lama dipertahankan.
     */
    public Complaint revise(String newTitle, String newDescription, String newBuilding, String newRoom,
                            Category newCategory, Urgency newUrgency, String newPhotoPath)
            throws ValidationException {
        validate(newTitle, newDescription, newBuilding, newRoom, newCategory, newUrgency);
        return new Complaint(id, userId, newTitle.trim(), newDescription.trim(), newBuilding.trim(),
                Texts.isBlank(newRoom) ? null : newRoom.trim(), newCategory, newUrgency, status,
                newPhotoPath == null ? photoPath : newPhotoPath, createdAt);
    }

    private static void validate(String title, String description, String building, String room,
                                 Category category, Urgency urgency) throws ValidationException {
        if (Texts.isBlank(title)) {
            throw new ValidationException("Judul pengaduan tidak boleh kosong");
        }
        if (title.trim().length() > MAX_TITLE) {
            throw new ValidationException("Judul maksimal " + MAX_TITLE + " karakter");
        }
        if (Texts.isBlank(description)) {
            throw new ValidationException("Deskripsi pengaduan tidak boleh kosong");
        }
        if (Texts.isBlank(building)) {
            throw new ValidationException("Gedung tidak boleh kosong");
        }
        if (building.trim().length() > MAX_BUILDING) {
            throw new ValidationException("Gedung maksimal " + MAX_BUILDING + " karakter");
        }
        if (room != null && room.trim().length() > MAX_ROOM) {
            throw new ValidationException("Ruangan maksimal " + MAX_ROOM + " karakter");
        }
        if (category == null) {
            throw new ValidationException("Kategori harus dipilih");
        }
        if (urgency == null) {
            throw new ValidationException("Tingkat urgensi harus dipilih");
        }
    }

    public Complaint withId(int newId) {
        return new Complaint(newId, userId, title, description, building, room,
                category, urgency, status, photoPath, createdAt);
    }

    /** Mengubah status sesuai aturan transisi. */
    public void changeStatus(ComplaintStatus next) throws ValidationException {
        if (next == null) {
            throw new ValidationException("Status baru harus dipilih");
        }
        if (!status.canTransitionTo(next)) {
            throw new ValidationException("Status tidak boleh berubah dari "
                    + status.getLabel() + " ke " + next.getLabel());
        }
        this.status = next;
    }

    public boolean isOwnedBy(int ownerId) {
        return userId == ownerId;
    }

    /** Pencocokan pencarian (case-insensitive) pada judul, gedung, dan ruangan. */
    public boolean matches(String query) {
        if (Texts.isBlank(query)) {
            return true;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        return title.toLowerCase(Locale.ROOT).contains(q)
                || building.toLowerCase(Locale.ROOT).contains(q)
                || (room != null && room.toLowerCase(Locale.ROOT).contains(q));
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getBuilding() { return building; }
    public String getRoom() { return room; }
    public Category getCategory() { return category; }
    public Urgency getUrgency() { return urgency; }
    public ComplaintStatus getStatus() { return status; }
    public String getPhotoPath() { return photoPath; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
