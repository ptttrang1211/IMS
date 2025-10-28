package com.springboot.fjb_02_mock.dto;



import com.springboot.fjb_02_mock.constraint.Status;

import java.util.List;

public class CandidateDetailsRespons {
	
	 private Status status;
     private String interviewNotes;
     private List<String> interviewers;

     // Getters and setters
     public Status getStatus() {
         return status;
     }

     public void setStatus(Status status) {
         this.status = status;
     }

     public String getInterviewNotes() {
         return interviewNotes;
     }

     public void setInterviewNotes(String interviewNotes) {
         this.interviewNotes = interviewNotes;
     }

     public List<String> getInterviewers() {
         return interviewers;
     }

     public void setInterviewers(List<String> interviewers) {
         this.interviewers = interviewers;
     }
 
}
