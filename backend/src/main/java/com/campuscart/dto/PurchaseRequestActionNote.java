package com.campuscart.dto;

import jakarta.validation.constraints.Size;

public class PurchaseRequestActionNote {

    @Size(max = 500, message = "Note cannot exceed 500 characters")
    private String note;

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
