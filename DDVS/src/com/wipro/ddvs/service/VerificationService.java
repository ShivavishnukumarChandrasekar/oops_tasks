package com.wipro.ddvs.service;

import java.util.ArrayList;

import com.wipro.ddvs.entity.Document;
import com.wipro.ddvs.entity.Officer;
import com.wipro.ddvs.entity.User;
import com.wipro.ddvs.entity.VerificationLog;
import com.wipro.ddvs.util.DocumentNotFoundException;
import com.wipro.ddvs.util.InvalidVerificationException;
import com.wipro.ddvs.util.OfficerNotFoundException;
import com.wipro.ddvs.util.UserNotFoundException;

public class VerificationService {

    private ArrayList<User> users;
    private ArrayList<Document> documents;
    private ArrayList<Officer> officers;
    private ArrayList<VerificationLog> logs;

    public VerificationService(ArrayList<User> users,
                               ArrayList<Document> documents,
                               ArrayList<Officer> officers,
                               ArrayList<VerificationLog> logs) {
        this.users = users;
        this.documents = documents;
        this.officers = officers;
        this.logs = logs;
    }

    public void addUser(User u) {
        for (User existing : users) {
            if (existing.getUserId().equals(u.getUserId())) {
                // simple uniqueness enforcement
                return;
            }
        }
        users.add(u);
    }

    public User findUser(String userId) throws UserNotFoundException {
        for (User u : users) {
            if (u.getUserId().equals(userId)) {
                return u;
            }
        }
        throw new UserNotFoundException("User not found: " + userId);
    }

    public void registerOfficer(Officer o) {
        for (Officer existing : officers) {
            if (existing.getOfficerId().equals(o.getOfficerId())) {
                return;
            }
        }
        officers.add(o);
    }

    public Officer findOfficer(String officerId) throws OfficerNotFoundException {
        for (Officer o : officers) {
            if (o.getOfficerId().equals(officerId)) {
                return o;
            }
        }
        throw new OfficerNotFoundException("Officer not found: " + officerId);
    }

    public void uploadDocument(Document d) throws UserNotFoundException {
        // ensure user exists
        findUser(d.getUserId());
        d.setStatus("PENDING");
        documents.add(d);
    }

    public Document findDocument(String documentId) throws DocumentNotFoundException {
        for (Document d : documents) {
            if (d.getDocumentId().equals(documentId)) {
                return d;
            }
        }
        throw new DocumentNotFoundException("Document not found: " + documentId);
    }

    public void assignOfficer(String documentId, String officerId)
            throws DocumentNotFoundException, OfficerNotFoundException, InvalidVerificationException {

        Document doc = findDocument(documentId);
        if (doc.getAssignedOfficerId() != null) {
            throw new InvalidVerificationException("Document already assigned to: " + doc.getAssignedOfficerId());
        }
        Officer officer = findOfficer(officerId);
        doc.setAssignedOfficerId(officer.getOfficerId());
        if (doc.getStatus().equals("PENDING")) {
            doc.setStatus("UNDER_REVIEW");
        }
    }

    public void updateStatus(String documentId, String newStatus)
            throws DocumentNotFoundException, InvalidVerificationException {

        Document doc = findDocument(documentId);
        String current = doc.getStatus();

        if (current.equals("VERIFIED") && newStatus.equals("UNDER_REVIEW")) {
            throw new InvalidVerificationException("Cannot move from VERIFIED to UNDER_REVIEW");
        }
        if (current.equals("REJECTED") && newStatus.equals("PENDING")) {
            throw new InvalidVerificationException("Cannot move from REJECTED to PENDING");
        }
        if (!(newStatus.equals("PENDING") ||
              newStatus.equals("UNDER_REVIEW") ||
              newStatus.equals("VERIFIED") ||
              newStatus.equals("REJECTED"))) {
            throw new InvalidVerificationException("Invalid status: " + newStatus);
        }

        doc.setStatus(newStatus);
    }

    public void addVerificationLog(String logId, String documentId,
                                   String officerId, String date, String notes)
            throws InvalidVerificationException, DocumentNotFoundException {

        if (notes == null || notes.trim().isEmpty()) {
            throw new InvalidVerificationException("Notes cannot be empty");
        }

        Document doc = findDocument(documentId);

        VerificationLog log = new VerificationLog(logId, doc.getDocumentId(),
                                                  officerId, date, notes);
        logs.add(log);
    }

    public ArrayList<VerificationLog> getLogsForDocument(String documentId)
            throws DocumentNotFoundException {
        findDocument(documentId); // ensure it exists
        ArrayList<VerificationLog> result = new ArrayList<>();
        for (VerificationLog log : logs) {
            if (log.getDocumentId().equals(documentId)) {
                result.add(log);
            }
        }
        return result;
    }

    public String generateVerificationReport(String documentId)
            throws DocumentNotFoundException {

        Document doc = findDocument(documentId);
        User user = null;
        Officer officer = null;

        for (User u : users) {
            if (u.getUserId().equals(doc.getUserId())) {
                user = u;
                break;
            }
        }
        if (doc.getAssignedOfficerId() != null) {
            for (Officer o : officers) {
                if (o.getOfficerId().equals(doc.getAssignedOfficerId())) {
                    officer = o;
                    break;
                }
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("=== Verification Report ===\n");
        sb.append("Document ID: ").append(doc.getDocumentId()).append("\n");
        sb.append("File Name : ").append(doc.getFileName()).append("\n");
        sb.append("Type      : ").append(doc.getDocType()).append("\n");
        sb.append("Status    : ").append(doc.getStatus()).append("\n\n");

        if (user != null) {
            sb.append("User ID   : ").append(user.getUserId()).append("\n");
            sb.append("User Name : ").append(user.getName()).append("\n");
            sb.append("User Email: ").append(user.getEmail()).append("\n\n");
        }

        if (officer != null) {
            sb.append("Officer ID  : ").append(officer.getOfficerId()).append("\n");
            sb.append("Officer Name: ").append(officer.getName()).append("\n");
            sb.append("Department  : ").append(officer.getDepartment()).append("\n\n");
        }

        sb.append("Logs:\n");
        for (VerificationLog log : logs) {
            if (log.getDocumentId().equals(documentId)) {
                sb.append("- [").append(log.getDate()).append("] ")
                  .append("Officer: ").append(log.getOfficerId())
                  .append(" | Notes: ").append(log.getNotes()).append("\n");
            }
        }

        return sb.toString();
    }
}
