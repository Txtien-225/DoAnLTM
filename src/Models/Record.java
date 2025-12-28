
package Models;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;


public class Record implements Serializable{

    private LocalDate date;
    private LocalTime time;
    private int score;
    private String level;
    // Tên môn học (vd: JAVA, C#, ...)
    private String subjectName;

    public Record() {
    }

    public Record(LocalDate date, LocalTime time, int score, String level) {
        this.date = date;
        this.time = time;
        this.score = score;
        this.level = level;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }
}
