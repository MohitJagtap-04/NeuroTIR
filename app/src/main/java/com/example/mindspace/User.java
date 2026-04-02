package com.example.mindspace;

import com.google.firebase.firestore.IgnoreExtraProperties;
import io.realm.RealmObject;
import io.realm.annotations.PrimaryKey;

@IgnoreExtraProperties
public class User extends RealmObject {
    @PrimaryKey
    private String _id = "";
    private String name = "";
    private String email = "";
    private String age_group = "";
    private boolean assessment_taken = false;
    private int last_adhd = 0;
    private int last_asd = 0;
    private int last_dys = 0;
    private boolean is_admin = false;

    public User() {}

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getAge_group() { return age_group; }
    public void setAge_group(String age_group) { this.age_group = age_group; }
    public boolean isAssessment_taken() { return assessment_taken; }
    public void setAssessment_taken(boolean assessment_taken) { this.assessment_taken = assessment_taken; }
    public int getLast_adhd() { return last_adhd; }
    public void setLast_adhd(int last_adhd) { this.last_adhd = last_adhd; }
    public int getLast_asd() { return last_asd; }
    public void setLast_asd(int last_asd) { this.last_asd = last_asd; }
    public int getLast_dys() { return last_dys; }
    public void setLast_dys(int last_dys) { this.last_dys = last_dys; }
    public boolean is_admin() { return is_admin; }
    public void set_admin(boolean is_admin) { this.is_admin = is_admin; }
}
