import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;

public class CourseRegistrationSystem {

    // Registration record class
    static class Registration {
        String studentId;
        String courseCode;

        Registration(String studentId, String courseCode) {
            this.studentId = studentId;
            this.courseCode = courseCode;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;

            if (!(obj instanceof Registration)) return false;

            Registration other = (Registration) obj;

            return studentId.equals(other.studentId)
                    && courseCode.equals(other.courseCode);
        }

        @Override
        public int hashCode() {
            return Objects.hash(studentId, courseCode);
        }

        @Override
        public String toString() {
            return "Student ID: " + studentId
                    + " | Course Code: " + courseCode;
        }
    }

    // Task 1: Concurrent List
    static CopyOnWriteArrayList<Registration> registrationList =
            new CopyOnWriteArrayList<>();

    // Task 2: Concurrent Set
    static Set<String> courseSet =
            ConcurrentHashMap.newKeySet();

    // Task 3: Concurrent Map
    static ConcurrentHashMap<String, String> studentCourseMap =
            new ConcurrentHashMap<>();

    // Task 4: Concurrent Queue
    static ConcurrentLinkedQueue<String> registrationQueue =
            new ConcurrentLinkedQueue<>();

    public static void main(String[] args) {

        createRegistrationData();

        task1ConcurrentList();

        task2ConcurrentSet();

        task3ConcurrentMap();

        task4ConcurrentQueue();

        task5ParallelStream();
    }

    // Create 50 registration records
    public static void createRegistrationData() {

        String[] courses = {
                "STIWK3014",
                "STIA1113",
                "STQS1013",
                "STIN1013",
                "STID1103"
        };

        for (int i = 1; i <= 50; i++) {

            String studentId =
                    String.format("S%04d", 1000 + i);

            String courseCode;

            if (i <= 15) {
                courseCode = courses[0];
            } else if (i <= 27) {
                courseCode = courses[1];
            } else if (i <= 37) {
                courseCode = courses[2];
            } else if (i <= 44) {
                courseCode = courses[3];
            } else {
                courseCode = courses[4];
            }

            Registration registration =
                    new Registration(studentId, courseCode);

            registrationList.add(registration);

            studentCourseMap.put(studentId, courseCode);
        }

        // Add registration requests
        for (int i = 1; i <= 8; i++) {
            registrationQueue.offer(
                    "Request-" + i +
                            ": Student S" + (1100 + i) +
                            " requests course registration"
            );
        }
    }

    // ==========================================
    // TASK 1: CONCURRENT LIST
    // ==========================================

    public static void task1ConcurrentList() {

        System.out.println("\n========== TASK 1: CONCURRENT LIST ==========");

        // Display all registration records
        System.out.println("\nAll Registration Records:");

        for (Registration registration : registrationList) {
            System.out.println(registration);
        }

        // Display total registration requests
        System.out.println("\nTotal Registration Requests: "
                + registrationList.size());

        // Check whether a specific registration exists
        Registration target =
                new Registration("S1001", "STIWK3014");

        System.out.println("Registration Exists: "
                + registrationList.contains(target));

        // Check whether a specific course exists
        String searchCourse = "STIWK3014";

        boolean courseExists = registrationList.stream()
                .anyMatch(r ->
                        r.courseCode.equals(searchCourse));

        System.out.println("Course " + searchCourse
                + " Exists: " + courseExists);

        // Retrieve registration at index 10
        System.out.println("Registration at Index 10: "
                + registrationList.get(10));
    }

    // ==========================================
    // TASK 2: CONCURRENT SET
    // ==========================================

    public static void task2ConcurrentSet() {

        System.out.println("\n========== TASK 2: CONCURRENT SET ==========");

        // Add course codes
        courseSet.add("STIWK3014");
        courseSet.add("STIA1113");
        courseSet.add("STQS1013");
        courseSet.add("STIN1013");
        courseSet.add("STID1103");

        // Attempt to add duplicate course codes
        System.out.println("\nAdding Duplicate STIWK3014: "
                + courseSet.add("STIWK3014"));

        System.out.println("Adding Duplicate STIA1113: "
                + courseSet.add("STIA1113"));

        // Display unique course codes
        System.out.println("\nUnique Course Codes:");

        for (String course : courseSet) {
            System.out.println(course);
        }

        // Check whether course exists
        System.out.println("\nDoes STQS1013 Exist? "
                + courseSet.contains("STQS1013"));

        // Remove a course code
        System.out.println("Removing STID1103: "
                + courseSet.remove("STID1103"));

        // Display total unique courses
        System.out.println("Total Unique Courses: "
                + courseSet.size());
    }

    // ==========================================
    // TASK 3: CONCURRENT MAP
    // ==========================================

    public static void task3ConcurrentMap() {

        System.out.println("\n========== TASK 3: CONCURRENT MAP ==========");

        // Display total records
        System.out.println("\nTotal Student Records: "
                + studentCourseMap.size());

        // Retrieve course registered by a student
        String studentId = "S1001";

        System.out.println("Course Registered by "
                + studentId + ": "
                + studentCourseMap.get(studentId));

        // Update course registration
        String updateStudent = "S1002";

        System.out.println("\nUpdating Course for "
                + updateStudent);

        String oldCourse =
                studentCourseMap.get(updateStudent);

        studentCourseMap.replace(
                updateStudent,
                "STQS1013"
        );

        System.out.println("Old Course: " + oldCourse);

        System.out.println("New Course: "
                + studentCourseMap.get(updateStudent));

        // Check whether student ID exists
        System.out.println("\nDoes S1005 Exist? "
                + studentCourseMap.containsKey("S1005"));

        // Remove student registration
        System.out.println("Removing S1050: "
                + studentCourseMap.remove("S1050"));

        // Display all registrations
        System.out.println("\nAll Student Registrations:");

        studentCourseMap.forEach((id, course) ->
                System.out.println(id + " -> " + course));
    }

    // ==========================================
    // TASK 4: CONCURRENT QUEUE
    // ==========================================

    public static void task4ConcurrentQueue() {

        System.out.println("\n========== TASK 4: CONCURRENT QUEUE ==========");

        // Display first waiting request
        System.out.println("\nFirst Request Waiting:");

        System.out.println(registrationQueue.peek());

        // Process requests one by one
        System.out.println("\nProcessing Registration Requests:");

        while (!registrationQueue.isEmpty()) {

            String request = registrationQueue.poll();

            if (request != null) {
                System.out.println("Processed: " + request);
            }
        }

        // Check whether queue is empty
        System.out.println("\nIs Queue Empty? "
                + registrationQueue.isEmpty());
    }

    // ==========================================
    // TASK 5: PARALLEL STREAM ANALYSIS
    // ==========================================

    public static void task5ParallelStream() {

        System.out.println("\n========== TASK 5: PARALLEL STREAM ANALYSIS ==========");

        // Thread-safe course registration counter
        ConcurrentHashMap<String, LongAdder> courseCounts =
                new ConcurrentHashMap<>();

        // Process registration records using Parallel Stream
        studentCourseMap.entrySet()
                .parallelStream()
                .forEach(entry -> {

                    String course = entry.getValue();

                    courseCounts.computeIfAbsent(
                            course,
                            key -> new LongAdder()
                    ).increment();

                    // Display thread names
                    System.out.println(
                            "Processing Student: " + entry.getKey()
                                    + " | Thread: "
                                    + Thread.currentThread().getName()
                    );
                });

        // Display number of students per course
        System.out.println("\nStudents Registered for Each Course:");

        courseCounts.forEach((course, count) ->
                System.out.println(
                        course + " = " + count.sum() + " students"
                )
        );

        // Identify most popular course
        Map.Entry<String, LongAdder> mostPopular =
                courseCounts.entrySet()
                        .stream()
                        .max(Comparator.comparingLong(
                                entry -> entry.getValue().sum()
                        ))
                        .orElse(null);

        if (mostPopular != null) {

            System.out.println("\nMost Popular Course: "
                    + mostPopular.getKey());

            System.out.println("Total Students: "
                    + mostPopular.getValue().sum());
        }

        // Count total registrations using parallelStream and filter
        long total = studentCourseMap.values()
                .parallelStream()
                .filter(Objects::nonNull)
                .count();

        System.out.println("\nTotal Registrations Analysed: "
                + total);
    }
}
