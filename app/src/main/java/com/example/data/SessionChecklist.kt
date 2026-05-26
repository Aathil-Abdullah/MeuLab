package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "session_checklists")
data class SessionChecklist(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    
    // Page 1: Session Details
    val instructorName: String,
    val date: String,
    val timeSlot: String,
    val course: String,
    val curriculumWeek: String,
    val studentsInClass: Int,
    
    // Page 2: Pre-Session Checklist
    val preSessionItems: String, // Comma-separated indices of checked items (e.g., "0,1,3,...")
    val preSessionNotes: String,
    val preSessionCompleted: Boolean,
    
    // Page 3: During-Session Checklist
    val duringSessionItems: String, // Comma-separated indices of checked items
    val duringSessionNotes: String,
    val duringSessionCompleted: Boolean,
    val skillsObserved: String, // Comma-separated indices of checked skills
    val rewardsGiven: String, // Comma-separated indices of checked rewards
    
    // Page 4: Post-Session Checklist
    val postSessionItems: String, // Comma-separated indices of checked items
    val objectivesAchieved: String, // "Yes", "Partially", "No"
    val studentConcerns: String,
    val missingDamagedNotes: String,
    val postSessionCompleted: Boolean,
    
    // Page 5: Confirmation
    val finalConfirmed: Boolean
)
