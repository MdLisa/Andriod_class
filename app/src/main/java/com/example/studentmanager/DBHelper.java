package com.example.studentmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.studentmanager.models.Course;
import com.example.studentmanager.models.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * 数据库工具类：负责三张表的创建、增删改查以及联表查询
 */
public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "StudentCourseSystem.db";
    private static final int DATABASE_VERSION = 2;

    // 表名定义
    public static final String TABLE_STUDENT = "Student";
    public static final String TABLE_COURSE = "Course";
    public static final String TABLE_SCORE = "Score";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. 创建 Student 表
        db.execSQL("CREATE TABLE " + TABLE_STUDENT + " (" +
                "id TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "gender TEXT, " +
                "age INTEGER, " +
                "phone TEXT)");

        // 2. 创建 Course 表
        db.execSQL("CREATE TABLE " + TABLE_COURSE + " (" +
                "id TEXT PRIMARY KEY, " +
                "name TEXT NOT NULL, " +
                "credit INTEGER)");

        // 3. 创建 Score 表 (多对多关联表)
        // 包含学号、课程号和成绩
        db.execSQL("CREATE TABLE " + TABLE_SCORE + " (" +
                "student_id TEXT, " +
                "course_id TEXT, " +
                "grade REAL, " +
                "PRIMARY KEY (student_id, course_id), " +
                "FOREIGN KEY(student_id) REFERENCES Student(id) ON DELETE CASCADE, " +
                "FOREIGN KEY(course_id) REFERENCES Course(id) ON DELETE CASCADE)");

        // 初始化默认数据
        initializeDefaultData(db);
    }

    private void initializeDefaultData(SQLiteDatabase db) {
        // 插入初始学生
        String[][] students = {
                {"2024001", "张三", "男", "20", "13800138001"},
                {"2024002", "李四", "女", "19", "13800138002"},
                {"2024003", "王五", "男", "21", "13800138003"},
                {"2024004", "赵六", "女", "20", "13800138004"}
        };
        for (String[] s : students) {
            ContentValues v = new ContentValues();
            v.put("id", s[0]);
            v.put("name", s[1]);
            v.put("gender", s[2]);
            v.put("age", Integer.parseInt(s[3]));
            v.put("phone", s[4]);
            db.insert(TABLE_STUDENT, null, v);
        }

        // 插入初始课程
        String[][] courses = {
                {"C001", "高等数学", "5"},
                {"C002", "大学英语", "3"},
                {"C003", "计算机导论", "4"},
                {"C004", "数据结构", "4"},
                {"C005", "数据库原理", "4"}
        };
        for (String[] c : courses) {
            ContentValues v = new ContentValues();
            v.put("id", c[0]);
            v.put("name", c[1]);
            v.put("credit", Integer.parseInt(c[2]));
            db.insert(TABLE_COURSE, null, v);
        }

        // 插入一些初始选课记录
        db.execSQL("INSERT INTO " + TABLE_SCORE + " (student_id, course_id, grade) VALUES ('2024001', 'C001', 95.0)");
        db.execSQL("INSERT INTO " + TABLE_SCORE + " (student_id, course_id, grade) VALUES ('2024001', 'C003', 88.5)");
        db.execSQL("INSERT INTO " + TABLE_SCORE + " (student_id, course_id, grade) VALUES ('2024002', 'C001', 92.0)");
        db.execSQL("INSERT INTO " + TABLE_SCORE + " (student_id, course_id, grade) VALUES ('2024002', 'C002', 85.0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCORE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENT);
        onCreate(db);
    }

    // --- 学生管理逻辑 ---

    public long insertStudent(Student s) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", s.getId());
        v.put("name", s.getName());
        v.put("gender", s.getGender());
        v.put("age", s.getAge());
        v.put("phone", s.getPhone());
        return db.insert(TABLE_STUDENT, null, v);
    }

    public List<Student> queryAllStudents() {
        return searchStudents("");
    }

    public List<Student> searchStudents(String query) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_STUDENT;
        String[] args = null;
        if (query != null && !query.isEmpty()) {
            sql += " WHERE id LIKE ? OR name LIKE ?";
            args = new String[]{"%" + query + "%", "%" + query + "%"};
        }
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            list.add(new Student(c.getString(0), c.getString(1), c.getString(2), c.getInt(3), c.getString(4)));
        }
        c.close();
        return list;
    }

    public int updateStudent(Student s) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", s.getName());
        v.put("gender", s.getGender());
        v.put("age", s.getAge());
        v.put("phone", s.getPhone());
        return db.update(TABLE_STUDENT, v, "id = ?", new String[]{s.getId()});
    }

    public void deleteStudent(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_STUDENT, "id = ?", new String[]{id});
        // 级联删除成绩记录
        db.delete(TABLE_SCORE, "student_id = ?", new String[]{id});
    }

    // --- 课程管理逻辑 ---

    public long insertCourse(Course c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("id", c.getId());
        v.put("name", c.getName());
        v.put("credit", c.getCredit());
        return db.insert(TABLE_COURSE, null, v);
    }

    public List<Course> queryAllCourses() {
        return searchCourses("");
    }

    public List<Course> searchCourses(String query) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + TABLE_COURSE;
        String[] args = null;
        if (query != null && !query.isEmpty()) {
            sql += " WHERE id LIKE ? OR name LIKE ?";
            args = new String[]{"%" + query + "%", "%" + query + "%"};
        }
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            list.add(new Course(c.getString(0), c.getString(1), c.getInt(2)));
        }
        c.close();
        return list;
    }

    public int updateCourse(Course c) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", c.getName());
        v.put("credit", c.getCredit());
        return db.update(TABLE_COURSE, v, "id = ?", new String[]{c.getId()});
    }

    public void deleteCourse(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_COURSE, "id = ?", new String[]{id});
        // 级联删除该课程的所有成绩记录
        db.delete(TABLE_SCORE, "course_id = ?", new String[]{id});
    }

    /**
     * 计算学生 加权平均分
     * 逻辑：查询该学生所有【已有成绩】课程的 (成绩 * 学分) 之和，除以【已有成绩】课程的总学分之和
     */
    public double calculateGPA(String studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        // 增加 WHERE s.grade IS NOT NULL 过滤掉没有成绩的课程
        String sql = "SELECT SUM(s.grade * c.credit), SUM(c.credit) " +
                "FROM " + TABLE_SCORE + " s " +
                "JOIN " + TABLE_COURSE + " c ON s.course_id = c.id " +
                "WHERE s.student_id = ? AND s.grade IS NOT NULL";
        Cursor cursor = db.rawQuery(sql, new String[]{studentId});
        double gpa = -1; // 默认 -1 表示没有录入任何成绩
        if (cursor.moveToFirst()) {
            if (!cursor.isNull(1)) { // 如果 SUM(c.credit) 不为 null，说明有匹配的记录
                double totalWeightedGrade = cursor.getDouble(0);
                int totalCredits = cursor.getInt(1);
                if (totalCredits > 0) {
                    gpa = totalWeightedGrade / totalCredits;
                }
            }
        }
        cursor.close();
        return gpa;
    }

    // --- 选课与成绩逻辑 (联表查询) ---

    public long addOrUpdateScore(String sid, String cid, Double grade) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("student_id", sid);
        v.put("course_id", cid);
        if (grade == null) {
            v.putNull("grade");
        } else {
            v.put("grade", grade);
        }
        return db.replace(TABLE_SCORE, null, v);
    }

    /**
     * 联表查询：按学号查询某个学生的所有选课记录及成绩
     * 逻辑：将 Score 表与 Course 表连接，通过 course_id 关联，获取课程名和学分
     */
    public Cursor queryScoresByStudent(String studentId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT c.name, c.credit, s.grade " +
                "FROM " + TABLE_SCORE + " s " +
                "JOIN " + TABLE_COURSE + " c ON s.course_id = c.id " +
                "WHERE s.student_id = ?";
        return db.rawQuery(sql, new String[]{studentId});
    }
}
