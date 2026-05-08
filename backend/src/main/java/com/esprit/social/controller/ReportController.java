package com.esprit.social.controller;

import com.esprit.social.dto.request.ReportRequest;
import com.esprit.social.dto.response.PageResponse;
import com.esprit.social.dto.response.ReportResponse;
import com.esprit.social.entity.Report;
import com.esprit.social.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    // =========================================================
    //  FrontOffice – Signaler
    // =========================================================

    /** POST /api/posts/{postId}/report → Signaler un post */
    @PostMapping("/api/posts/{postId}/report")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReportResponse> reportPost(
            @PathVariable Long postId,
            @Valid @RequestBody ReportRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reportService.reportPost(postId, req));
    }

    /** POST /api/posts/{postId}/comments/{commentId}/report → Signaler un commentaire */
    @PostMapping("/api/posts/{postId}/comments/{commentId}/report")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ReportResponse> reportComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @Valid @RequestBody ReportRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reportService.reportComment(postId, commentId, req));
    }

    // =========================================================
    //  BackOffice – Administration des signalements (ADMIN)
    // =========================================================

    /** GET /api/admin/reports?page=0&size=20 → Signalements en attente */
    @GetMapping("/api/admin/reports")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<ReportResponse>> getPendingReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reportService.getPendingReports(page, size));
    }

    /** GET /api/admin/reports/all → Tous les signalements */
    @GetMapping("/api/admin/reports/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<ReportResponse>> getAllReports(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reportService.getAllReports(page, size));
    }

    /** PATCH /api/admin/reports/{id}/resolve?status=RESOLVED → Résoudre un signalement */
    @PatchMapping("/api/admin/reports/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ReportResponse> resolveReport(
            @PathVariable Long id,
            @RequestParam Report.ReportStatus status) {
        return ResponseEntity.ok(reportService.resolveReport(id, status));
    }
}
