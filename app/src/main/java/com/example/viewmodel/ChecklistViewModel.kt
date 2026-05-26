package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChecklistRepository
import com.example.data.SessionChecklist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.Locale

class ChecklistViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ChecklistRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ChecklistRepository(db.sessionChecklistDao())
    }

    val submissions: StateFlow<List<SessionChecklist>> = repository.allChecklists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current page: 0 = Details, 1 = Pre-Session, 2 = During-Session, 3 = Post-Session, 4 = Final Confirmation, 5 = Submitted Success Screen
    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    // Page 1 States
    private val _instructorName = MutableStateFlow("")
    val instructorName = _instructorName.asStateFlow()

    private val _date = MutableStateFlow(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
    val date = _date.asStateFlow()

    private val _timeSlot = MutableStateFlow("")
    val timeSlot = _timeSlot.asStateFlow()

    private val _course = MutableStateFlow("")
    val course = _course.asStateFlow()

    private val _curriculumWeek = MutableStateFlow("")
    val curriculumWeek = _curriculumWeek.asStateFlow()

    private val _studentsInClass = MutableStateFlow("")
    val studentsInClass = _studentsInClass.asStateFlow()

    // Page 2 States (Pre-Session)
    private val _preCheckedItems = MutableStateFlow<Set<Int>>(emptySet())
    val preCheckedItems = _preCheckedItems.asStateFlow()

    private val _preSessionNotes = MutableStateFlow("")
    val preSessionNotes = _preSessionNotes.asStateFlow()

    private val _preConfirmedClassReady = MutableStateFlow(false)
    val preConfirmedClassReady = _preConfirmedClassReady.asStateFlow()

    // Page 3 States (During-Session)
    private val _duringCheckedItems = MutableStateFlow<Set<Int>>(emptySet())
    val duringCheckedItems = _duringCheckedItems.asStateFlow()

    private val _skillsObserved = MutableStateFlow<Set<Int>>(emptySet())
    val skillsObserved = _skillsObserved.asStateFlow()

    private val _rewardsGiven = MutableStateFlow<Set<Int>>(emptySet())
    val rewardsGiven = _rewardsGiven.asStateFlow()

    private val _duringSessionNotes = MutableStateFlow("")
    val duringSessionNotes = _duringSessionNotes.asStateFlow()

    private val _duringConfirmedActive = MutableStateFlow(false)
    val duringConfirmedActive = _duringConfirmedActive.asStateFlow()

    // Page 4 States (Post-Session)
    private val _postCheckedItems = MutableStateFlow<Set<Int>>(emptySet())
    val postCheckedItems = _postCheckedItems.asStateFlow()

    private val _objectivesAchieved = MutableStateFlow("") // "Yes", "Partially", "No"
    val objectivesAchieved = _objectivesAchieved.asStateFlow()

    private val _studentConcerns = MutableStateFlow("")
    val studentConcerns = _studentConcerns.asStateFlow()

    private val _missingDamagedNotes = MutableStateFlow("")
    val missingDamagedNotes = _missingDamagedNotes.asStateFlow()

    private val _postConfirmedFinished = MutableStateFlow(false)
    val postConfirmedFinished = _postConfirmedFinished.asStateFlow()

    // Page 5 States
    private val _finalConfirmed = MutableStateFlow(false)
    val finalConfirmed = _finalConfirmed.asStateFlow()

    // Wizard Error / Validation Messages
    private val _validationError = MutableStateFlow<String?>(null)
    val validationError = _validationError.asStateFlow()

    // Admin Filter States
    private val _filterInstructor = MutableStateFlow("")
    val filterInstructor = _filterInstructor.asStateFlow()

    private val _filterDate = MutableStateFlow("")
    val filterDate = _filterDate.asStateFlow()

    private val _filterCourse = MutableStateFlow("")
    val filterCourse = _filterCourse.asStateFlow()

    // "All", "Fully Completed", "Incomplete"
    private val _filterCompletion = MutableStateFlow("All")
    val filterCompletion = _filterCompletion.asStateFlow()

    // Filtered checklists
    val filteredSubmissions: StateFlow<List<SessionChecklist>> = combine(
        submissions,
        _filterInstructor,
        _filterDate,
        _filterCourse,
        _filterCompletion
    ) { list, inst, dt, crs, compl ->
        list.filter { item ->
            val matchesInstructor = inst.isEmpty() || item.instructorName.equals(inst, ignoreCase = true)
            val matchesDate = dt.isEmpty() || item.date == dt
            val matchesCourse = crs.isEmpty() || item.course.equals(crs, ignoreCase = true)
            val matchesCompletion = when (compl) {
                "Fully Completed" -> item.preSessionCompleted && item.duringSessionCompleted && item.postSessionCompleted && item.finalConfirmed
                "Incomplete" -> !(item.preSessionCompleted && item.duringSessionCompleted && item.postSessionCompleted && item.finalConfirmed)
                else -> true
            }
            matchesInstructor && matchesDate && matchesCourse && matchesCompletion
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Option Lists
    val instructorsList = listOf(
        "Aathil", "Anish", "Rashini / Roshini", "Minduli", "Hamad",
        "Kaushila", "Ms. Soneli", "Madhushi", "Thulith", "Selaka", "Sachintha", "Sankaja"
    )

    val timeSlotsList = listOf(
        "10:00 AM – 12:00 PM",
        "1:00 PM – 3:00 PM",
        "3:30 PM – 5:30 PM"
    )

    val coursesList = listOf("KX1", "KX2", "KX3")

    val curriculumWeeksList = (1..15).map { "Week $it" }

    val preSessionQuestions = listOf(
        "Lesson plan reviewed",
        "Session objective understood",
        "Materials, tools, and kits prepared",
        "Laptops/devices charged and ready",
        "Internet/software/platforms checked",
        "Worksheets/resources ready",
        "Classroom/workspace arranged safely",
        "Attendance list checked",
        "New students/trial students noted",
        "Parent messages or special instructions checked",
        "Backup activity prepared",
        "Safety rules reviewed",
        "Required software/platforms ready: Scratch, Tinkercad, Code.org, Arduino IDE, CapCut, Plotagon",
        "Students welcomed before class starts"
    )

    val duringSessionQuestions = listOf(
        "Students welcomed warmly",
        "Warm-up activity or class slogan completed",
        "Attendance taken",
        "Previous lesson recapped",
        "Today’s objective explained clearly",
        "Activity demonstrated step by step",
        "Students allowed to try by themselves first",
        "Students encouraged to make mistakes and learn from them",
        "Debugging/problem-solving guided by instructor",
        "Students supported with hints, not direct answers",
        "Students kept engaged through discussion, challenge, or competition",
        "Reward system used: stars, points, praise, badges, etc.",
        "Safety monitored during activities",
        "Time managed properly",
        "Photos/videos of student work taken if needed",
        "Session objective checked before ending"
    )

    val skillsQuestions = listOf(
        "Collaboration observed",
        "Communication observed",
        "Critical thinking observed",
        "Creativity observed",
        "Problem-solving observed",
        "Leadership/initiative observed"
    )

    val rewardsQuestions = listOf(
        "Star of the Day",
        "Debugger of the Day",
        "Best Team Player",
        "Creative Thinker",
        "Most Improved",
        "Helpful Student",
        "Not given today"
    )

    val postSessionQuestions = listOf(
        "Students left safely / handed over to parents",
        "Classroom cleaned and organized",
        "Tools, kits, and devices collected",
        "Materials safely stored",
        "Missing or damaged items checked",
        "Attendance record updated",
        "Student progress notes written",
        "Photos/videos uploaded if required",
        "Student project files saved/backed up if needed",
        "Parent/admin concerns noted",
        "Team/operations updates shared",
        "Follow-up tasks identified",
        "Materials to replace/restock noted",
        "Next session preparation needs checked"
    )

    // Form Navigation & Modifiers
    fun setPage(page: Int) {
        _currentPage.value = page
        _validationError.value = null
    }

    fun nextPage(): Boolean {
        _validationError.value = null
        val current = _currentPage.value
        when (current) {
            0 -> {
                // Validate Page 1
                if (_instructorName.value.isEmpty()) {
                    _validationError.value = "Please select an Instructor Name"
                    return false
                }
                if (_date.value.isEmpty()) {
                    _validationError.value = "Please select a Date"
                    return false
                }
                if (_timeSlot.value.isEmpty()) {
                    _validationError.value = "Please select a Time Slot"
                    return false
                }
                if (_course.value.isEmpty()) {
                    _validationError.value = "Please select a Course"
                    return false
                }
                if (_curriculumWeek.value.isEmpty()) {
                    _validationError.value = "Please select a Curriculum Week"
                    return false
                }
                val studentCount = _studentsInClass.value.toIntOrNull()
                if (studentCount == null || studentCount < 0) {
                    _validationError.value = "Please enter students in class count"
                    return false
                }
                _currentPage.value = 1
                return true
            }
            1 -> {
                // Validate Page 2 (Pre-Session)
                if (!_preConfirmedClassReady.value) {
                    _validationError.value = "Please confirm the class is ready to begin"
                    return false
                }
                _currentPage.value = 2
                return true
            }
            2 -> {
                // Validate Page 3 (During-Session)
                if (!_duringConfirmedActive.value) {
                    _validationError.value = "Please confirm that the session was delivered actively"
                    return false
                }
                _currentPage.value = 3
                return true
            }
            3 -> {
                // Validate Page 4 (Post-Session)
                if (_objectivesAchieved.value.isEmpty()) {
                    _validationError.value = "Please answer: 'Were the session objectives achieved?'"
                    return false
                }
                if (!_postConfirmedFinished.value) {
                    _validationError.value = "Please confirm all post-session tasks have been completed"
                    return false
                }
                _currentPage.value = 4
                return true
            }
        }
        return false
    }

    fun prevPage() {
        _validationError.value = null
        if (_currentPage.value > 0) {
            _currentPage.value -= 1
        }
    }

    // Input handlers
    fun setInstructorName(name: String) { _instructorName.value = name }
    fun setDate(d: String) { _date.value = d }
    fun setTimeSlot(slot: String) { _timeSlot.value = slot }
    fun setCourse(crs: String) { _course.value = crs }
    fun setCurriculumWeek(week: String) { _curriculumWeek.value = week }
    fun setStudentsInClass(amt: String) { _studentsInClass.value = amt }

    fun togglePreItem(index: Int) {
        val current = _preCheckedItems.value.toMutableSet()
        if (current.contains(index)) current.remove(index) else current.add(index)
        _preCheckedItems.value = current
    }

    fun setPreSessionNotes(notes: String) { _preSessionNotes.value = notes }
    fun setPreConfirmedClassReady(conf: Boolean) { _preConfirmedClassReady.value = conf }

    fun toggleDuringItem(index: Int) {
        val current = _duringCheckedItems.value.toMutableSet()
        if (current.contains(index)) current.remove(index) else current.add(index)
        _duringCheckedItems.value = current
    }

    fun toggleSkillObserved(index: Int) {
        val current = _skillsObserved.value.toMutableSet()
        if (current.contains(index)) current.remove(index) else current.add(index)
        _skillsObserved.value = current
    }

    fun toggleRewardGiven(index: Int) {
        val current = _rewardsGiven.value.toMutableSet()
        if (current.contains(index)) current.remove(index) else current.add(index)
        _rewardsGiven.value = current
    }

    fun setDuringSessionNotes(notes: String) { _duringSessionNotes.value = notes }
    fun setDuringConfirmedActive(conf: Boolean) { _duringConfirmedActive.value = conf }

    fun togglePostItem(index: Int) {
        val current = _postCheckedItems.value.toMutableSet()
        if (current.contains(index)) current.remove(index) else current.add(index)
        _postCheckedItems.value = current
    }

    fun setObjectivesAchieved(obj: String) { _objectivesAchieved.value = obj }
    fun setStudentConcerns(concerns: String) { _studentConcerns.value = concerns }
    fun setMissingDamagedNotes(items: String) { _missingDamagedNotes.value = items }
    fun setPostConfirmedFinished(conf: Boolean) { _postConfirmedFinished.value = conf }

    fun setFinalConfirmed(conf: Boolean) { _finalConfirmed.value = conf }

    // Submit Action
    fun submitChecklist() {
        if (!_finalConfirmed.value) {
            _validationError.value = "Please check the final confirmation statement"
            return
        }

        viewModelScope.launch {
            val checklist = SessionChecklist(
                instructorName = _instructorName.value,
                date = _date.value,
                timeSlot = _timeSlot.value,
                course = _course.value,
                curriculumWeek = _curriculumWeek.value,
                studentsInClass = _studentsInClass.value.toIntOrNull() ?: 0,
                
                preSessionItems = _preCheckedItems.value.joinToString(","),
                preSessionNotes = _preSessionNotes.value,
                preSessionCompleted = _preConfirmedClassReady.value,
                
                duringSessionItems = _duringCheckedItems.value.joinToString(","),
                duringSessionNotes = _duringSessionNotes.value,
                duringSessionCompleted = _duringConfirmedActive.value,
                skillsObserved = _skillsObserved.value.joinToString(","),
                rewardsGiven = _rewardsGiven.value.joinToString(","),
                
                postSessionItems = _postCheckedItems.value.joinToString(","),
                objectivesAchieved = _objectivesAchieved.value,
                studentConcerns = _studentConcerns.value,
                missingDamagedNotes = _missingDamagedNotes.value,
                postSessionCompleted = _postConfirmedFinished.value,
                
                finalConfirmed = _finalConfirmed.value
            )

            repository.insertChecklist(checklist)
            _currentPage.value = 5 // Go to Submitted State Page
        }
    }

    // Reset Checklist
    fun resetChecklist() {
        _currentPage.value = 0
        _instructorName.value = ""
        _date.value = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        _timeSlot.value = ""
        _course.value = ""
        _curriculumWeek.value = ""
        _studentsInClass.value = ""
        
        _preCheckedItems.value = emptySet()
        _preSessionNotes.value = ""
        _preConfirmedClassReady.value = false
        
        _duringCheckedItems.value = emptySet()
        _skillsObserved.value = emptySet()
        _rewardsGiven.value = emptySet()
        _duringSessionNotes.value = ""
        _duringConfirmedActive.value = false
        
        _postCheckedItems.value = emptySet()
        _objectivesAchieved.value = ""
        _studentConcerns.value = ""
        _missingDamagedNotes.value = ""
        _postConfirmedFinished.value = false
        
        _finalConfirmed.value = false
        _validationError.value = null
    }

    fun setFilterInstructor(name: String) { _filterInstructor.value = name }
    fun setFilterDate(d: String) { _filterDate.value = d }
    fun setFilterCourse(c: String) { _filterCourse.value = c }
    fun setFilterCompletion(comp: String) { _filterCompletion.value = comp }
    
    fun deleteSubmission(id: Long) {
        viewModelScope.launch {
            repository.deleteChecklistById(id)
        }
    }
}
