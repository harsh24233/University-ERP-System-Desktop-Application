package edu.univ.erp.service;

import edu.univ.erp.data.InstructorDAO;

import java.util.List;
import java.util.Map;

//handles business logic and validation before calling DAO for service layer for instructor operations
public class InstructorService {

    private final InstructorDAO instructorDAO;

    public InstructorService() {
        this.instructorDAO = new InstructorDAO();
    }

    //assigned section for instructor
    public List<Map<String, Object>> getMySections(int userId) {
        Integer instructorId = instructorDAO.getInstructorId(userId);
        if (instructorId == null) {
            return List.of();
        }
        return instructorDAO.getInstructorSections(instructorId);
    }

    //student entrollment in particular section
    public List<Map<String, Object>> getSectionStudents(int userId, int sectionId) {
        Integer instructorId = instructorDAO.getInstructorId(userId);
        if (instructorId == null) {
            return List.of();
        }

        // Verify this section belongs to this instructor
        if (!instructorDAO.isMySec(instructorId, sectionId)) {
            return List.of();
        }

        return instructorDAO.getSectionEnrollments(sectionId);
    }

    //update the score for student
    public String enterScores(int userId, int enrollmentId, Double quizScore,
                              Double midtermScore, Double endsemScore) {
        //check maintenance mode
        if (instructorDAO.isMaintenanceMode()) {
            return "ERROR: System is in maintenance mode. Cannot update scores.";
        }
        Integer instructorId = instructorDAO.getInstructorId(userId);
        if (instructorId == null) {
            return "ERROR: Instructor profile not found.";
        }
        //check valid  scores (0-100)
        if (!isValidScore(quizScore) || !isValidScore(midtermScore) || !isValidScore(endsemScore)) {
            return "ERROR: Scores must be between 0 and 100.";
        }

        //check enrollment belongs to instructor section
        if (!instructorDAO.isMyEnrollment(instructorId, enrollmentId)) {
            return "ERROR: Not your section.";
        }
        boolean success = instructorDAO.updateScores(enrollmentId, quizScore, midtermScore, endsemScore);
        if (success) {
            return "SUCCESS: Scores updated successfully.";
        } else {
            return "ERROR: Failed to update scores.";
        }
    }

    //compute final grade with criteria as quiz 20 midsem 30 and endsem 50in percentage
    public String computeFinalGrade(int userId, int enrollmentId) {
        //check maintenance mode
        if (instructorDAO.isMaintenanceMode()) {
            return "ERROR: System is in maintenance mode. Cannot compute grades.";
        }
        Integer instructorId = instructorDAO.getInstructorId(userId);
        if (instructorId == null) {
            return "ERROR: Instructor profile not found.";
        }
        //check if enrollment in instructor section
        if (!instructorDAO.isMyEnrollment(instructorId, enrollmentId)) {
            return "ERROR: Not your section.";
        }
        //get scores
        Map<String, Object> scores = instructorDAO.getEnrollmentScores(enrollmentId);
        if (scores == null) {
            return "ERROR: Enrollment not found.";
        }

        Object quizObj = scores.get("quiz_score");
        Object midtermObj = scores.get("midterm_score");
        Object endsemObj = scores.get("endsem_score");

        //check if all scores are entered
        if (quizObj == null || midtermObj == null || endsemObj == null) {
            return "ERROR: All scores (Quiz, Midterm, End-Sem) must be entered before computing final grade.";
        }
        double quiz = ((Number) quizObj).doubleValue();
        double midterm = ((Number) midtermObj).doubleValue();
        double endsem = ((Number) endsemObj).doubleValue();
        //final grading formula also in report file
        double finalScore = (quiz * 0.20) + (midterm * 0.30) + (endsem * 0.50);
        //which letter and grade to give
        String letterGrade;
        double gradePoint;

        if (finalScore >= 90) {
            letterGrade = "A";
            gradePoint = 4.0;
        }
        else if (finalScore >= 80) {
            letterGrade = "B";
            gradePoint = 3.0;
        }
        else if (finalScore >= 70) {
            letterGrade = "C";
            gradePoint = 2.0;
        }
        else if (finalScore >= 60) {
            letterGrade = "D";
            gradePoint = 1.0;
        }
        else {
            letterGrade = "F";
            gradePoint = 0.0;
        }
        //save final grade
        boolean success = instructorDAO.saveFinalGrade(enrollmentId, letterGrade, gradePoint);
        if (success) {
            return "SUCCESS: Final grade computed: " + letterGrade + " (" + String.format("%.2f", finalScore) + "%)";
        }
        else {
            return "ERROR: Failed to save final grade.";
        }
    }
    //section stats for instructor
    public Map<String, Object> getSectionStats(int userId, int sectionId) {
        Integer instructorId = instructorDAO.getInstructorId(userId);
        if (instructorId == null) {
            return Map.of();
        }
        if (!instructorDAO.isMySec(instructorId, sectionId)) {
            return Map.of();
        }
        return instructorDAO.getSectionStatistics(sectionId);
    }

    //check if maintenance is on or off
    public boolean isMaintenanceMode() {
        return instructorDAO.isMaintenanceMode();
    }

    //valid score check
    private boolean isValidScore(Double score) {
        return score == null || (score >= 0 && score <= 100);
    }
}