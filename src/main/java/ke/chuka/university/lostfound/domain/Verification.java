package ke.chuka.university.lostfound.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents an ownership verification request.
 */
public class Verification {
    private Long id;
    private Long matchId;
    private Long claimantId;
    private String claimantName;
    private String submittedSerialNumber;
    private String submittedMarkings;
    private String verificationNotes;  // Stores answers to verification questions
    private VerificationStatus status;
    private Long reviewedBy;
    private String reviewerName;
    private String reviewNotes;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;

    // Transient field
    private Match match;

    public Verification() {
        this.submittedAt = LocalDateTime.now();
        this.status = VerificationStatus.PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }

    public Long getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(Long claimantId) {
        this.claimantId = claimantId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getSubmittedSerialNumber() {
        return submittedSerialNumber;
    }

    public void setSubmittedSerialNumber(String submittedSerialNumber) {
        this.submittedSerialNumber = submittedSerialNumber;
    }

    public String getSubmittedMarkings() {
        return submittedMarkings;
    }

    public void setSubmittedMarkings(String submittedMarkings) {
        this.submittedMarkings = submittedMarkings;
    }

    public String getVerificationNotes() {
        return verificationNotes;
    }

    public void setVerificationNotes(String verificationNotes) {
        this.verificationNotes = verificationNotes;
    }

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public Long getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getReviewNotes() {
        return reviewNotes;
    }

    public void setReviewNotes(String reviewNotes) {
        this.reviewNotes = reviewNotes;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public Match getMatch() {
        return match;
    }

    public void setMatch(Match match) {
        this.match = match;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Verification that = (Verification) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Verification{" +
                "id=" + id +
                ", matchId=" + matchId +
                ", claimant='" + claimantName + '\'' +
                ", status=" + status +
                '}';
    }
}
