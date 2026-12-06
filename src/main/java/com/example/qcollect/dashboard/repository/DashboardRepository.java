package com.example.qcollect.dashboard.repository;

import com.example.qcollect.submission.entity.Submission;
import com.example.qcollect.submission.enums.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface DashboardRepository
        extends JpaRepository<Submission, UUID> {

    // ==========================
    // PROJECT DASHBOARD
    // ==========================

    @Query("""
        SELECT COUNT(f)
        FROM Form f
        WHERE f.project.id = :projectId
          AND f.active = true
    """)
    Long countForms(UUID projectId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.id = :projectId
    """)
    Long countSubmissions(UUID projectId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.id = :projectId
          AND s.status = :status
    """)
    Long countByStatus(
            UUID projectId,
            SubmissionStatus status
    );

    @Query("""
        SELECT COUNT(pu)
        FROM ProjectUser pu
        JOIN Role r ON pu.roleId = r.id
        WHERE pu.projectId = :projectId
          AND r.name = :role
    """)
    Long countMembersByRole(
            UUID projectId,
            String role
    );

    // ==========================
    // ACCESSOR DASHBOARD
    // ==========================

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.accessor.id = :userId
    """)
    Long countAccessorSubmissions(UUID userId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.accessor.id = :userId
          AND s.status = :status
    """)
    Long countAccessorByStatus(
            UUID userId,
            SubmissionStatus status
    );

    // ==========================
    // QUALITY CHECKER
    // ==========================

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.qualityChecker.id = :userId
    """)
    Long countQcReviewed(UUID userId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.status = 'SUBMITTED'
    """)
    Long pendingReviews();

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.status = 'SUBMITTED'
          AND s.form.project.id IN (
              SELECT pu.projectId
              FROM ProjectUser pu
              JOIN Role r ON pu.roleId = r.id
              WHERE pu.userId = :userId
                AND r.name = 'QUALITY_CHECKER'
                AND pu.active = true
                AND r.active = true
          )
    """)
    Long pendingReviewsForQc(@Param("userId") UUID userId);

    // ==========================
    // GLOBAL COUNTS
    // ==========================

    @Query("""
        SELECT COUNT(p)
        FROM Project p
    """)
    Long totalProjects();

    @Query("""
        SELECT COUNT(f)
        FROM Form f
    """)
    Long totalForms();

    @Query("""
        SELECT COUNT(u)
        FROM User u
    """)
    Long totalUsers();

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
    """)
    Long totalSubmissions();

    @Query("""
        SELECT COUNT(p)
        FROM Project p
        WHERE p.tenantId = :tenantId
          AND p.active = true
    """)
    Long countProjectsByTenant(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT COUNT(f)
        FROM Form f
        WHERE f.project.tenantId = :tenantId
          AND f.active = true
    """)
    Long countFormsByTenant(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT COUNT(u)
        FROM User u
        WHERE u.tenantId = :tenantId
          AND u.active = true
    """)
    Long countUsersByTenant(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.tenantId = :tenantId
    """)
    Long countSubmissionsByTenant(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.tenantId = :tenantId
          AND s.status = :status
    """)
    Long countByTenantAndStatus(
            @Param("tenantId") UUID tenantId,
            @Param("status") SubmissionStatus status
    );

    @Query("""
        SELECT COUNT(p)
        FROM Project p
        WHERE p.id IN :projectIds
          AND p.active = true
    """)
    Long countProjectsByIds(@Param("projectIds") Collection<UUID> projectIds);

    @Query("""
        SELECT COUNT(f)
        FROM Form f
        WHERE f.project.id IN :projectIds
          AND f.active = true
    """)
    Long countFormsByProjectIds(@Param("projectIds") Collection<UUID> projectIds);

    @Query("""
        SELECT COUNT(DISTINCT pu.userId)
        FROM ProjectUser pu
        WHERE pu.projectId IN :projectIds
          AND pu.active = true
    """)
    Long countMembersByProjectIds(@Param("projectIds") Collection<UUID> projectIds);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.id IN :projectIds
    """)
    Long countSubmissionsByProjectIds(@Param("projectIds") Collection<UUID> projectIds);

    @Query("""
        SELECT COUNT(s)
        FROM Submission s
        WHERE s.form.project.id IN :projectIds
          AND s.status = :status
    """)
    Long countByProjectIdsAndStatus(
            @Param("projectIds") Collection<UUID> projectIds,
            @Param("status") SubmissionStatus status
    );

    // ==========================
    // RECENT ACTIVITY
    // ==========================

    @Query("""
        SELECT s
        FROM Submission s
        ORDER BY s.createdAt DESC
    """)
    List<Submission> recentActivities();

    @Query("""
        SELECT s
        FROM Submission s
        WHERE s.form.project.tenantId = :tenantId
        ORDER BY s.createdAt DESC
    """)
    List<Submission> recentActivitiesByTenant(@Param("tenantId") UUID tenantId);

    @Query("""
        SELECT s
        FROM Submission s
        WHERE s.form.project.id IN :projectIds
        ORDER BY s.createdAt DESC
    """)
    List<Submission> recentActivitiesByProjectIds(
            @Param("projectIds") Collection<UUID> projectIds);

    // ==========================
    // TREND
    // ==========================

    @Query("""
        SELECT s
        FROM Submission s
        WHERE s.createdAt >= :startDate
        ORDER BY s.createdAt
    """)
    List<Submission> submissionTrend(
            LocalDateTime startDate
    );

    @Query("""
        SELECT s
        FROM Submission s
        WHERE s.createdAt >= :startDate
          AND s.form.project.tenantId = :tenantId
        ORDER BY s.createdAt
    """)
    List<Submission> submissionTrendByTenant(
            @Param("startDate") LocalDateTime startDate,
            @Param("tenantId") UUID tenantId
    );

    @Query("""
        SELECT s
        FROM Submission s
        WHERE s.createdAt >= :startDate
          AND s.form.project.id IN :projectIds
        ORDER BY s.createdAt
    """)
    List<Submission> submissionTrendByProjectIds(
            @Param("startDate") LocalDateTime startDate,
            @Param("projectIds") Collection<UUID> projectIds
    );

    @Query("""
SELECT COUNT(s)
FROM Submission s
WHERE s.status = :status
""")
    Long countAllByStatus(SubmissionStatus status);

    @Query("""
SELECT COUNT(s)
FROM Submission s
WHERE s.qualityChecker.id = :userId
AND s.status = :status
""")
    Long countQcByStatus(
            UUID userId,
            SubmissionStatus status
    );

    List<Submission> findByForm_Project_IdAndStatus(
            UUID projectId,
            SubmissionStatus status);


}
