package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.service.CandidateService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

// Turns on Mockito annotations without starting Spring
@ExtendWith(MockitoExtension.class)
class CandidateControllerTest {

    private static final Long ID = 1L;
    private static final String NAME = "Jane";
    private static final String EMAIL = "jane@example.com";
    private static final String FIELD = "Computer Science";

    // Fake service: we decide what it returns
    @Mock
    private CandidateService candidateService;

    // Real controller, with the fake service injected
    @InjectMocks
    private CandidateController candidateController;

    // ---------- GET /api/candidates ----------

    @Test
    void getAllCandidates_withoutFilter_returnsAllCandidates() {
        // Arrange
        List<Candidate> candidates = List.of(new Candidate(), new Candidate());
        when(candidateService.getAllCandidates()).thenReturn(candidates);

        // Act: null means the optional fieldOfStudy was not sent
        ResponseEntity<List<Candidate>> response =
                candidateController.getAllCandidates(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidates, response.getBody());
        verify(candidateService).getAllCandidates();
        // Also proves the field-of-study method was not called
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getAllCandidates_withFilter_returnsFilteredCandidates() {
        // Arrange
        List<Candidate> candidates = List.of(new Candidate());
        when(candidateService.getCandidatesByFieldOfStudy(FIELD)).thenReturn(candidates);

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getAllCandidates(FIELD);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidates, response.getBody());
        verify(candidateService).getCandidatesByFieldOfStudy(FIELD);
        // Also proves getAllCandidates() was not called
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getAllCandidates_withoutFilter_returnsEmptyList() {
        // Arrange
        when(candidateService.getAllCandidates()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getAllCandidates(null);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody());
        verify(candidateService).getAllCandidates();
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getAllCandidates_withFilter_returnsEmptyList_whenNoMatch() {
        // Arrange
        when(candidateService.getCandidatesByFieldOfStudy(FIELD))
                .thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getAllCandidates(FIELD);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody());
        verify(candidateService).getCandidatesByFieldOfStudy(FIELD);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getAllCandidates_throwsException_whenServiceFails() {
        // Arrange
        RuntimeException error = new RuntimeException("Database error");
        when(candidateService.getAllCandidates()).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.getAllCandidates(null));

        // Assert
        assertSame(error, thrown);
        verify(candidateService).getAllCandidates();
    }

    // ---------- GET /api/candidates/{id} ----------

    @Test
    void getCandidateById_returnsCandidate() {
        // Arrange
        Candidate candidate = new Candidate();
        when(candidateService.getCandidateById(ID)).thenReturn(candidate);

        // Act
        ResponseEntity<Candidate> response = candidateController.getCandidateById(ID);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidate, response.getBody());
        verify(candidateService).getCandidateById(ID);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getCandidateById_throwsException_whenServiceFails() {
        // Arrange
        RuntimeException error = new RuntimeException("Candidate not found");
        when(candidateService.getCandidateById(ID)).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.getCandidateById(ID));

        // Assert
        assertSame(error, thrown);
        verify(candidateService).getCandidateById(ID);
    }

    // ---------- POST /api/candidates ----------

    @Test
    void createCandidate_returnsCreatedCandidate() {
        // Arrange
        Candidate request = new Candidate();
        Candidate created = new Candidate();
        when(candidateService.createCandidate(request)).thenReturn(created);

        // Act
        ResponseEntity<Candidate> response = candidateController.createCandidate(request);

        // Assert
        // The controller returns 200 today. Change OK to CREATED once it returns 201.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(created, response.getBody());
        verify(candidateService).createCandidate(request);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void createCandidate_throwsException_whenServiceFails() {
        // Arrange
        Candidate request = new Candidate();
        RuntimeException error = new RuntimeException("Could not save");
        when(candidateService.createCandidate(request)).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.createCandidate(request));

        // Assert
        assertSame(error, thrown);
        verify(candidateService).createCandidate(request);
    }

    // ---------- PUT /api/candidates/{id} ----------

    @Test
    void updateCandidate_returnsUpdatedCandidate() {
        // Arrange
        Candidate request = new Candidate();
        Candidate updated = new Candidate();
        when(candidateService.updateCandidate(ID, request)).thenReturn(updated);

        // Act
        ResponseEntity<Candidate> response =
                candidateController.updateCandidate(ID, request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(updated, response.getBody());
        verify(candidateService).updateCandidate(ID, request);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void updateCandidate_throwsException_whenServiceFails() {
        // Arrange
        Candidate request = new Candidate();
        RuntimeException error = new RuntimeException("Candidate not found");
        when(candidateService.updateCandidate(ID, request)).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.updateCandidate(ID, request));

        // Assert
        assertSame(error, thrown);
        verify(candidateService).updateCandidate(ID, request);
    }

    // ---------- DELETE /api/candidates/{id} ----------

    @Test
    void deleteCandidate_returnsNoContent() {
        // Arrange: nothing to set up, a mock does nothing by default

        // Act
        ResponseEntity<Void> response = candidateController.deleteCandidate(ID);

        // Assert
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(candidateService).deleteCandidate(ID);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void deleteCandidate_throwsException_whenServiceFails() {
        // Arrange: void methods need doThrow(...).when(...)
        RuntimeException error = new RuntimeException("Candidate not found");
        doThrow(error).when(candidateService).deleteCandidate(ID);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.deleteCandidate(ID));

        // Assert
        assertSame(error, thrown);
        verify(candidateService).deleteCandidate(ID);
    }

    // ---------- GET /api/candidates/search/{name} ----------
    // atLeastOnce() is used for name and email because the controller
    // currently calls the service twice in those two methods.

    @Test
    void getCandidateByName_returnsCandidates() {
        // Arrange
        List<Candidate> candidates = List.of(new Candidate());
        when(candidateService.getCandidateByName(NAME)).thenReturn(candidates);

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getCandidateByName(NAME);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidates, response.getBody());
        verify(candidateService, atLeastOnce()).getCandidateByName(NAME);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getCandidateByName_returnsEmptyList_whenNoMatch() {
        // Arrange
        when(candidateService.getCandidateByName(NAME)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getCandidateByName(NAME);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody());
        verify(candidateService, atLeastOnce()).getCandidateByName(NAME);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getCandidateByName_throwsException_whenServiceFails() {
        // Arrange
        RuntimeException error = new RuntimeException("Database error");
        when(candidateService.getCandidateByName(NAME)).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.getCandidateByName(NAME));

        // Assert
        assertSame(error, thrown);
        verify(candidateService, atLeastOnce()).getCandidateByName(NAME);
    }

    // ---------- GET /api/candidates/email/{email} ----------

    @Test
    void getCandidateByEmail_returnsCandidates() {
        // Arrange
        List<Candidate> candidates = List.of(new Candidate());
        when(candidateService.getCandidateByEmail(EMAIL)).thenReturn(candidates);

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getCandidateByEmail(EMAIL);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(candidates, response.getBody());
        verify(candidateService, atLeastOnce()).getCandidateByEmail(EMAIL);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getCandidateByEmail_returnsEmptyList_whenNoMatch() {
        // Arrange
        when(candidateService.getCandidateByEmail(EMAIL)).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<Candidate>> response =
                candidateController.getCandidateByEmail(EMAIL);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Collections.emptyList(), response.getBody());
        verify(candidateService, atLeastOnce()).getCandidateByEmail(EMAIL);
        verifyNoMoreInteractions(candidateService);
    }

    @Test
    void getCandidateByEmail_throwsException_whenServiceFails() {
        // Arrange
        RuntimeException error = new RuntimeException("Database error");
        when(candidateService.getCandidateByEmail(EMAIL)).thenThrow(error);

        // Act
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> candidateController.getCandidateByEmail(EMAIL));

        // Assert
        assertSame(error, thrown);
        verify(candidateService, atLeastOnce()).getCandidateByEmail(EMAIL);
    }
}