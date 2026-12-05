package com.example.qcollect.mobile.service;

import com.example.qcollect.common.exception.ResourceNotFoundException;
import com.example.qcollect.form.entity.Form;
import com.example.qcollect.form.repository.FormRepository;
import com.example.qcollect.formversion.entity.FormVersion;
import com.example.qcollect.formversion.repository.FormVersionRepository;
import com.example.qcollect.integration.cloudinary.CloudinaryStorageService;
import com.example.qcollect.mobile.dto.MobileSurveyResponse;
import com.example.qcollect.project.entity.Project;
import com.example.qcollect.project.repository.ProjectUserRepository;
import com.example.qcollect.audit.service.AuditHelper;
import com.example.qcollect.submission.repository.SubmissionPhotoRepository;
import com.example.qcollect.submission.repository.SubmissionRepository;
import com.example.qcollect.submission.service.SubmissionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MobileServiceDownloadSurveyTest {

    @Mock
    private FormRepository formRepository;
    @Mock
    private FormVersionRepository formVersionRepository;
    @Mock
    private ProjectUserRepository projectUserRepository;
    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private SubmissionPhotoRepository submissionPhotoRepository;
    @Mock
    private SubmissionService submissionService;
    @Mock
    private CloudinaryStorageService cloudinaryStorageService;
    @Mock
    private AuditHelper auditHelper;

    @InjectMocks
    private MobileServiceImpl mobileService;

    @Test
    void projectAdminMemberCanDownloadPublishedSurvey() {
        UUID formId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID paUserId = UUID.randomUUID();

        Project project = new Project();
        project.setId(projectId);
        project.setName("Road Project");

        Form form = new Form();
        form.setId(formId);
        form.setName("FullStack Test");
        form.setProject(project);
        form.setActive(true);

        FormVersion version = new FormVersion();
        version.setVersion(1);
        version.setSurveyJson("{\"pages\":[]}");
        version.setPublished(true);

        when(formRepository.findByIdAndActiveTrue(formId)).thenReturn(Optional.of(form));
        when(projectUserRepository.existsByProjectIdAndUserIdAndActiveTrue(projectId, paUserId))
                .thenReturn(true);
        when(formVersionRepository.findTopByForm_IdAndPublishedTrueOrderByVersionDesc(formId))
                .thenReturn(Optional.of(version));

        MobileSurveyResponse response = mobileService.downloadSurvey(formId, paUserId);

        assertEquals(formId, response.getFormId());
        assertEquals(projectId, response.getProjectId());
        assertEquals(1, response.getVersion());
    }

    @Test
    void nonMemberCannotDownloadSurvey() {
        UUID formId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        UUID strangerId = UUID.randomUUID();

        Project project = new Project();
        project.setId(projectId);

        Form form = new Form();
        form.setId(formId);
        form.setProject(project);
        form.setActive(true);

        when(formRepository.findByIdAndActiveTrue(formId)).thenReturn(Optional.of(form));
        when(projectUserRepository.existsByProjectIdAndUserIdAndActiveTrue(projectId, strangerId))
                .thenReturn(false);

        assertThrows(ResourceNotFoundException.class,
                () -> mobileService.downloadSurvey(formId, strangerId));
    }
}
