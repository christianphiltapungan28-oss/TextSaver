package com.example.myapplication;

public class RecordModel {
    private String id;
    private String firstText;
    private String secondText;

    public RecordModel() {
        // Default constructor required for Firebase
    }

    public RecordModel(String id, String firstText, String secondText) {
        this.id = id;
        this.firstText = firstText;
        this.secondText = secondText;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstText() {
        return firstText;
    }

    public void setFirstText(String firstText) {
        this.firstText = firstText;
    }

    public String getSecondText() {
        return secondText;
    }

    public void setSecondText(String secondText) {
        this.secondText = secondText;
    }
}
