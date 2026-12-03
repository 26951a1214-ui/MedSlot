# MedSlot - Personal Health Appointment Scheduler (Java + HTML/CSS)

Team MedSlot | Course: Object Oriented Programming | Problem 35, Health and Wellness

## How to run
Needs JDK 11+ (uses only the built-in JDK, no framework or database).

    javac *.java
    java WebServer      then open http://localhost:8080
    java Main           (console version)

Run the commands from inside this folder (WebServer reads index.html from the current directory).

## Classes
- Patient: patientId, name (private fields, getters, toString())
- Appointment: id, patient, date, time, reason, status | cancel(), toString()
- ClinicScheduler: ArrayList of patients and appointments | book(), cancel(), isSlotTaken(), listByDate()
- SlotConflictException: extends Exception, thrown on double-booking
- Main: console menu | WebServer: local server connecting index.html to ClinicScheduler

## OOP concepts
Encapsulation (private fields + validation), Inheritance (SlotConflictException extends Exception),
Polymorphism (toString() overridden), Abstraction (ClinicScheduler hides conflict logic).

## Features
Book, cancel, daily list (sorted by time), same doctor/date/time conflict block, validation.

## Assumptions
One sample doctor (Dr. Sharma), clinic hours 09:00-17:00, sample patients P101 and P102,
in-memory data (resets when the program stops), no database or login.

## Test cases
TC-1 valid booking -> confirmed | TC-2 same slot again -> conflict | TC-3 cancel then rebook -> allowed |
TC-4 empty field / bad time / outside hours / new patient without name -> rejected
