package com.wipro.ddvs.entity;

public class Document {
    private String documentId;
    private String userId;
    private String fileName;
    private String docType;
    private String status;            // PENDING, UNDER_REVIEW, VERIFIED, REJECTED
    private String assignedOfficerId; // can be null

    public Document() { }

    public Document(String documentId, String userId, String fileName,
                    String docType, String status, String assignedOfficerId) {
        this.documentId = documentId;
        this.userId = userId;
        this.fileName = fileName;
        this.docType = docType;
        this.status = status;
        this.assignedOfficerId = assignedOfficerId;
    }

    public String getDocumentId() { return documentId; }
    public void setDocumentId(String documentId) { this.documentId = documentId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public String getDocType() { return docType; }
    public void setDocType(String docType) { this.docType = docType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignedOfficerId() { return assignedOfficerId; }
    public void setAssignedOfficerId(String assignedOfficerId) {
        this.assignedOfficerId = assignedOfficerId;
    }
}
