package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SessionChecklist
import com.example.viewmodel.ChecklistViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistApp(
    viewModel: ChecklistViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Checklist Wizard, 1 = Admin Portal

    // Watch submitting success status in-session
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Meu Labs Logo",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Meu Labs Check",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            )
                            Text(
                                text = "Instructor Session Checklist",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    if (selectedTab == 0 && currentPage < 5) {
                        IconButton(
                            onClick = { viewModel.resetChecklist() },
                            modifier = Modifier.testTag("reset_checklist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Form",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Edit, contentDescription = "Checklist Form") },
                    label = { Text("Submit Session") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.List, contentDescription = "Admin Portal") },
                    label = { Text("Admin Portal") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (selectedTab == 0) {
                // Checklist Wizard Form Flow
                ChecklistWizard(
                    viewModel = viewModel,
                    onGoToAdmin = { selectedTab = 1 }
                )
            } else {
                // Admin Portal
                AdminPortal(viewModel = viewModel)
            }
        }
    }
}

// ==========================================
// CHECKLIST WIZARD FLOW SCREEN COMPONENT
// ==========================================
@Composable
fun ChecklistWizard(
    viewModel: ChecklistViewModel,
    onGoToAdmin: () -> Unit
) {
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val validationError by viewModel.validationError.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Render Progress Stepper for steps 1 to 5 (pages 0 to 4)
        if (currentPage < 5) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                WizardProgressStepper(currentStep = currentPage)
            }
        }

        // Display validation messages nicely
        AnimatedVisibility(
            visible = validationError != null,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            validationError?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Dynamic Form Page Swapper
        Box(modifier = Modifier.weight(1f)) {
            when (currentPage) {
                0 -> PageSessionDetails(viewModel = viewModel)
                1 -> PagePreSession(viewModel = viewModel)
                2 -> PageDuringSession(viewModel = viewModel)
                3 -> PagePostSession(viewModel = viewModel)
                4 -> PageFinalConfirmation(viewModel = viewModel)
                5 -> PageSubmittedSuccess(
                    viewModel = viewModel,
                    onGoToAdmin = onGoToAdmin
                )
            }
        }
    }
}

// ==========================================
// PROGRESS STEPPER COMPONENT
// ==========================================
@Composable
fun WizardProgressStepper(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val steps = listOf("Details", "Pre", "During", "Post", "Review")
        steps.forEachIndexed { index, label ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(
                            if (index == currentStep) {
                                MaterialTheme.colorScheme.primary
                            } else if (index < currentStep) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentStep) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    } else {
                        Text(
                            text = (index + 1).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (index == currentStep) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = if (index == currentStep) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    }
                )
            }
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .weight(0.4f)
                        .background(
                            if (index < currentStep) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )
                )
            }
        }
    }
}

// ==========================================
// PAGE 1: SESSION DETAILS
// ==========================================
@Composable
fun PageSessionDetails(viewModel: ChecklistViewModel) {
    val instructorName by viewModel.instructorName.collectAsStateWithLifecycle()
    val date by viewModel.date.collectAsStateWithLifecycle()
    val timeSlot by viewModel.timeSlot.collectAsStateWithLifecycle()
    val course by viewModel.course.collectAsStateWithLifecycle()
    val curriculumWeek by viewModel.curriculumWeek.collectAsStateWithLifecycle()
    val studentsInClass by viewModel.studentsInClass.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderSection(
                title = "Session Details",
                subtitle = "Fill in core session details to start"
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Instructor Name Dropdown
                    StemDropdownSelector(
                        label = "Instructor Name",
                        selectedValue = instructorName,
                        options = viewModel.instructorsList,
                        onValueChange = { viewModel.setInstructorName(it) },
                        icon = Icons.Default.Person,
                        modifier = Modifier.testTag("instructor_name_dropdown")
                    )

                    // Date Picker Input
                    StemDatePicker(
                        label = "Session Date",
                        selectedValue = date,
                        onValueChange = { viewModel.setDate(it) },
                        modifier = Modifier.testTag("date_picker")
                    )

                    // Time Slot Dropdown
                    StemDropdownSelector(
                        label = "Time Slot",
                        selectedValue = timeSlot,
                        options = viewModel.timeSlotsList,
                        onValueChange = { viewModel.setTimeSlot(it) },
                        icon = Icons.Default.Search, // Time slots
                        modifier = Modifier.testTag("time_slot_dropdown")
                    )

                    // Course Dropdown
                    StemDropdownSelector(
                        label = "Course",
                        selectedValue = course,
                        options = viewModel.coursesList,
                        onValueChange = { viewModel.setCourse(it) },
                        icon = Icons.Default.Home, // Representative icon
                        modifier = Modifier.testTag("course_dropdown")
                    )

                    // Curriculum Week Dropdown
                    StemDropdownSelector(
                        label = "Curriculum Week",
                        selectedValue = curriculumWeek,
                        options = viewModel.curriculumWeeksList,
                        onValueChange = { viewModel.setCurriculumWeek(it) },
                        icon = Icons.Default.List,
                        modifier = Modifier.testTag("curriculum_week_dropdown")
                    )

                    // Students in Class Number input
                    OutlinedTextField(
                        value = studentsInClass,
                        onValueChange = { viewModel.setStudentsInClass(it) },
                        label = { Text("Students in Class") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        placeholder = { Text("Enter student count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("students_in_class_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        )
                    )
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.nextPage() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("continue_to_pre_session_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Continue to Pre-Session Checklist",
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = "Next")
            }
        }
    }
}

// ==========================================
// PAGE 2: PRE-SESSION CHECKLIST
// ==========================================
@Composable
fun PagePreSession(viewModel: ChecklistViewModel) {
    val preCheckedItems by viewModel.preCheckedItems.collectAsStateWithLifecycle()
    val preNotes by viewModel.preSessionNotes.collectAsStateWithLifecycle()
    val preConfirmedClassReady by viewModel.preConfirmedClassReady.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderSection(
                title = "Pre-Session Checklist",
                subtitle = "Complete this checklist before starting the class."
            )
        }

        itemsIndexed(viewModel.preSessionQuestions) { index, itemText ->
            StemChecklistItem(
                text = itemText,
                checked = preCheckedItems.contains(index),
                onCheckedChange = { viewModel.togglePreItem(index) },
                modifier = Modifier.testTag("pre_checklist_item_$index")
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pre-session notes / issues",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    OutlinedTextField(
                        value = preNotes,
                        onValueChange = { viewModel.setPreSessionNotes(it) },
                        placeholder = { Text("E.g., Missing one laptop, slow Wifi, late students...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp)
                            .testTag("pre_session_notes_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        )
                    )
                }
            }
        }

        item {
            StemConfirmationCheckbox(
                text = "I confirm that the class is ready to begin.",
                checked = preConfirmedClassReady,
                onCheckedChange = { viewModel.setPreConfirmedClassReady(it) },
                modifier = Modifier.testTag("pre_confirm_checkbox")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.prevPage() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.nextPage() },
                    modifier = Modifier
                        .weight(2f)
                        .height(54.dp)
                        .testTag("save_pre_session_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save & Continue", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = "Continue")
                }
            }
        }
    }
}

// ==========================================
// PAGE 3: DURING-SESSION CHECKLIST
// ==========================================
@Composable
fun PageDuringSession(viewModel: ChecklistViewModel) {
    val duringCheckedItems by viewModel.duringCheckedItems.collectAsStateWithLifecycle()
    val skillsObserved by viewModel.skillsObserved.collectAsStateWithLifecycle()
    val rewardsGiven by viewModel.rewardsGiven.collectAsStateWithLifecycle()
    val duringNotes by viewModel.duringSessionNotes.collectAsStateWithLifecycle()
    val duringConfirmedActive by viewModel.duringConfirmedActive.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeaderSection(
                title = "During-Session Checklist",
                subtitle = "Complete this during or immediately after the class to confirm lesson delivery."
            )
        }

        // Section header
        item {
            SectionSubheading(title = "Core Delivery Checklist")
        }

        itemsIndexed(viewModel.duringSessionQuestions) { index, itemText ->
            StemChecklistItem(
                text = itemText,
                checked = duringCheckedItems.contains(index),
                onCheckedChange = { viewModel.toggleDuringItem(index) },
                modifier = Modifier.testTag("during_checklist_item_$index")
            )
        }

        // Section 2: 21st Century Skills Check
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionSubheading(title = "21st Century Skills Check")
        }

        itemsIndexed(viewModel.skillsQuestions) { index, skillText ->
            StemChecklistItem(
                text = skillText,
                checked = skillsObserved.contains(index),
                onCheckedChange = { viewModel.toggleSkillObserved(index) },
                modifier = Modifier.testTag("skill_item_$index")
            )
        }

        // Section 3: Reward / Recognition Given Today
        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionSubheading(title = "Reward / Recognition Given Today")
        }

        itemsIndexed(viewModel.rewardsQuestions) { index, rewardText ->
            StemChecklistItem(
                text = rewardText,
                checked = rewardsGiven.contains(index),
                onCheckedChange = { viewModel.toggleRewardGiven(index) },
                modifier = Modifier.testTag("reward_item_$index")
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "During-session notes",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    OutlinedTextField(
                        value = duringNotes,
                        onValueChange = { viewModel.setDuringSessionNotes(it) },
                        placeholder = { Text("E.g., Group 2 struggled initially with coding loops but finished successfully...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp)
                            .testTag("during_session_notes_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        )
                    )
                }
            }
        }

        item {
            StemConfirmationCheckbox(
                text = "I confirm that the session was delivered actively and students were supported properly.",
                checked = duringConfirmedActive,
                onCheckedChange = { viewModel.setDuringConfirmedActive(it) },
                modifier = Modifier.testTag("during_confirm_checkbox")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.prevPage() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.nextPage() },
                    modifier = Modifier
                        .weight(2f)
                        .height(54.dp)
                        .testTag("save_during_session_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save & Continue", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = "Continue")
                }
            }
        }
    }
}

// ==========================================
// PAGE 4: POST-SESSION CHECKLIST
// ==========================================
@Composable
fun PagePostSession(viewModel: ChecklistViewModel) {
    val postCheckedItems by viewModel.postCheckedItems.collectAsStateWithLifecycle()
    val objectivesAchieved by viewModel.objectivesAchieved.collectAsStateWithLifecycle()
    val studentConcerns by viewModel.studentConcerns.collectAsStateWithLifecycle()
    val missingDamagedNotes by viewModel.missingDamagedNotes.collectAsStateWithLifecycle()
    val postConfirmedFinished by viewModel.postConfirmedFinished.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeaderSection(
                title = "Post-Session Checklist",
                subtitle = "Complete this after the class before leaving."
            )
        }

        item {
            SectionSubheading(title = "Teardown & Cleanup Checklist")
        }

        itemsIndexed(viewModel.postSessionQuestions) { index, itemText ->
            StemChecklistItem(
                text = itemText,
                checked = postCheckedItems.contains(index),
                onCheckedChange = { viewModel.togglePostItem(index) },
                modifier = Modifier.testTag("post_checklist_item_$index")
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            SectionSubheading(title = "Objectives Achievement")
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Were the session objectives achieved?",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    
                    val options = listOf("Yes", "Partially", "No")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        options.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setObjectivesAchieved(option) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (objectivesAchieved == option),
                                    onClick = { viewModel.setObjectivesAchieved(option) },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Any student concerns or follow-up needed?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    OutlinedTextField(
                        value = studentConcerns,
                        onValueChange = { viewModel.setStudentConcerns(it) },
                        placeholder = { Text("E.g., Sahan needs worksheets printed, Thilina was absent...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp)
                            .testTag("student_concerns_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        )
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Any missing/damaged items?",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    OutlinedTextField(
                        value = missingDamagedNotes,
                        onValueChange = { viewModel.setMissingDamagedNotes(it) },
                        placeholder = { Text("E.g., USB cable faulty on slot 4, Arduino pin bent...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 90.dp)
                            .testTag("missing_damaged_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        )
                    )
                }
            }
        }

        item {
            StemConfirmationCheckbox(
                text = "I confirm that all post-session tasks have been completed.",
                checked = postConfirmedFinished,
                onCheckedChange = { viewModel.setPostConfirmedFinished(it) },
                modifier = Modifier.testTag("post_confirm_checkbox")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.prevPage() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.nextPage() },
                    modifier = Modifier
                        .weight(2f)
                        .height(54.dp)
                        .testTag("save_post_session_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save & Review", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = "Review")
                }
            }
        }
    }
}

// ==========================================
// PAGE 5: FINAL CONFIRMATION
// ==========================================
@Composable
fun PageFinalConfirmation(viewModel: ChecklistViewModel) {
    val instructorName by viewModel.instructorName.collectAsStateWithLifecycle()
    val date by viewModel.date.collectAsStateWithLifecycle()
    val timeSlot by viewModel.timeSlot.collectAsStateWithLifecycle()
    val course by viewModel.course.collectAsStateWithLifecycle()
    val curriculumWeek by viewModel.curriculumWeek.collectAsStateWithLifecycle()
    val studentsInClass by viewModel.studentsInClass.collectAsStateWithLifecycle()

    val preSessionCompleted by viewModel.preConfirmedClassReady.collectAsStateWithLifecycle()
    val duringSessionCompleted by viewModel.duringConfirmedActive.collectAsStateWithLifecycle()
    val postSessionCompleted by viewModel.postConfirmedFinished.collectAsStateWithLifecycle()

    val preCheckedCount by viewModel.preCheckedItems.collectAsStateWithLifecycle()
    val duringCheckedCount by viewModel.duringCheckedItems.collectAsStateWithLifecycle()
    val postCheckedCount by viewModel.postCheckedItems.collectAsStateWithLifecycle()

    val finalConfirmed by viewModel.finalConfirmed.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeaderSection(
                title = "Final Review & Submit",
                subtitle = "Confirm accurate completion logs below"
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Session Profile",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileReviewRow(label = "Instructor Name", value = instructorName)
                        ProfileReviewRow(label = "Session Date", value = date)
                        ProfileReviewRow(label = "Time Slot", value = timeSlot)
                        ProfileReviewRow(label = "Course Program", value = course)
                        ProfileReviewRow(label = "Curriculum Week", value = curriculumWeek)
                        ProfileReviewRow(label = "Class Size", value = "$studentsInClass students")
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    Text(
                        text = "Completion Statuses",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusReviewRow(
                            title = "Pre-Session Checklist",
                            subtitle = "${preCheckedCount.size}/${viewModel.preSessionQuestions.size} tasks ticked",
                            completed = preSessionCompleted
                        )
                        StatusReviewRow(
                            title = "During-Session Checklist",
                            subtitle = "${duringCheckedCount.size}/${viewModel.duringSessionQuestions.size} tasks ticked",
                            completed = duringSessionCompleted
                        )
                        StatusReviewRow(
                            title = "Post-Session Checklist",
                            subtitle = "${postCheckedCount.size}/${viewModel.postSessionQuestions.size} tasks ticked",
                            completed = postSessionCompleted
                        )
                    }
                }
            }
        }

        item {
            StemConfirmationCheckbox(
                text = "I confirm that all required checklists for this session have been completed accurately.",
                checked = finalConfirmed,
                onCheckedChange = { viewModel.setFinalConfirmed(it) },
                modifier = Modifier.testTag("final_confirm_checkbox")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.prevPage() },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }

                Button(
                    onClick = { viewModel.submitChecklist() },
                    enabled = finalConfirmed,
                    modifier = Modifier
                        .weight(2f)
                        .height(54.dp)
                        .testTag("submit_checklist_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Submit")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Session Checklist", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

// ==========================================
// PAGE 6: SUBMITTED SUCCESS STATE
// ==========================================
@Composable
fun PageSubmittedSuccess(
    viewModel: ChecklistViewModel,
    onGoToAdmin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Success checkmark",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(70.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Submission Successful!",
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Thank you. Your instructor session checklist has been submitted successfully.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = { viewModel.resetChecklist() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("new_checklist_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "New")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start New Checklist", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onGoToAdmin,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("success_go_to_admin_button"),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.List, contentDescription = "Admin")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Go to Admin Portal", style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold))
        }
    }
}

// ==========================================
// ADMIN PORTAL
// ==========================================
@Composable
fun AdminPortal(viewModel: ChecklistViewModel) {
    val submissions by viewModel.filteredSubmissions.collectAsStateWithLifecycle()
    
    val filterInst by viewModel.filterInstructor.collectAsStateWithLifecycle()
    val filterDate by viewModel.filterDate.collectAsStateWithLifecycle()
    val filterCourse by viewModel.filterCourse.collectAsStateWithLifecycle()
    val filterCompletion by viewModel.filterCompletion.collectAsStateWithLifecycle()

    var showFilters by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderSection(
                    title = "Admin Portal",
                    subtitle = "Review and filter checklist records"
                )

                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            if (showFilters) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else Color.Transparent
                        )
                ) {
                    Icon(
                        imageVector = if (showFilters) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = "Toggle Filters",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        if (showFilters) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Filter Submissions",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        )

                        // Instructor Filter dropdown
                        val allInstructors = listOf("") + viewModel.instructorsList
                        StemDropdownSelector(
                            label = "Instructor Filter (All)",
                            selectedValue = filterInst,
                            options = allInstructors.map { it.ifEmpty { "All" } },
                            onValueChange = { 
                                val selected = if (it == "All") "" else it
                                viewModel.setFilterInstructor(selected) 
                            }
                        )

                        val allCourses = listOf("") + viewModel.coursesList
                        StemDropdownSelector(
                            label = "Course Program (All)",
                            selectedValue = filterCourse,
                            options = allCourses.map { it.ifEmpty { "All" } },
                            onValueChange = { 
                                val selected = if (it == "All") "" else it
                                viewModel.setFilterCourse(selected) 
                            }
                        )

                        // Completion state selector
                        StemDropdownSelector(
                            label = "Checklist Goal Completion",
                            selectedValue = filterCompletion,
                            options = listOf("All", "Fully Completed", "Incomplete"),
                            onValueChange = { viewModel.setFilterCompletion(it) }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                viewModel.setFilterInstructor("")
                                viewModel.setFilterDate("")
                                viewModel.setFilterCourse("")
                                viewModel.setFilterCompletion("All")
                            }) {
                                Text("Reset Filters", color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }

        if (submissions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = "Empty",
                            modifier = Modifier.size(60.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        )
                        Text(
                            text = "No records found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            items(submissions) { submission ->
                AdminChecklistCard(
                    submission = submission,
                    onDelete = { viewModel.deleteSubmission(submission.id) },
                    viewModel = viewModel
                )
            }
        }
    }
}

// ==========================================
// EXPANDABLE ADMIN CARD FOR COMPLETED SUBMISSIONS
// ==========================================
@Composable
fun AdminChecklistCard(
    submission: SessionChecklist,
    onDelete: () -> Unit,
    viewModel: ChecklistViewModel
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = submission.instructorName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = "${submission.course} • ${submission.curriculumWeek} • ${submission.timeSlot}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val formattedDate = submission.date
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        contentColor = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = formattedDate,
                            modifier = Modifier.padding(4.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Expand details",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }

            // Checklist Summary Checkbox pills
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompletionIndicatorPill(label = "Pre", completed = submission.preSessionCompleted)
                CompletionIndicatorPill(label = "During", completed = submission.duringSessionCompleted)
                CompletionIndicatorPill(label = "Post", completed = submission.postSessionCompleted)
                CompletionIndicatorPill(label = "Final", completed = submission.finalConfirmed)
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // Profile Details Block
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProfileReviewRow(label = "Class Size", value = "${submission.studentsInClass} students")
                        ProfileReviewRow(label = "Submitted Time", value = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(submission.timestamp)))
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // Pre-Session Block details
                    ChecklistCategoryDetails(
                        title = "Pre-Session",
                        completed = submission.preSessionCompleted,
                        tickedCount = submission.preSessionItems.split(",").filter { it.isNotEmpty() }.size,
                        totalCount = viewModel.preSessionQuestions.size,
                        notes = submission.preSessionNotes
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // During-Session Block Details
                    ChecklistCategoryDetails(
                        title = "During-Session",
                        completed = submission.duringSessionCompleted,
                        tickedCount = submission.duringSessionItems.split(",").filter { it.isNotEmpty() }.size,
                        totalCount = viewModel.duringSessionQuestions.size,
                        notes = submission.duringSessionNotes,
                        extraChildren = {
                            if (submission.skillsObserved.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Observed 21st Century Skills:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                )
                                val skillList = submission.skillsObserved.split(",").mapNotNull { it.toIntOrNull() }
                                skillList.forEach { sidx ->
                                    if (sidx in viewModel.skillsQuestions.indices) {
                                        Text("• ${viewModel.skillsQuestions[sidx]}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            if (submission.rewardsGiven.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rewards Shared Today:",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                )
                                val rewardList = submission.rewardsGiven.split(",").mapNotNull { it.toIntOrNull() }
                                rewardList.forEach { ridx ->
                                    if (ridx in viewModel.rewardsQuestions.indices) {
                                        Text("🏆 ${viewModel.rewardsQuestions[ridx]}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

                    // Post-Session Block Details
                    ChecklistCategoryDetails(
                        title = "Post-Session",
                        completed = submission.postSessionCompleted,
                        tickedCount = submission.postSessionItems.split(",").filter { it.isNotEmpty() }.size,
                        totalCount = viewModel.postSessionQuestions.size,
                        notes = if (submission.studentConcerns.isNotEmpty()) "Concerns: ${submission.studentConcerns}" else "",
                        extraChildren = {
                            ProfileReviewRow(label = "Objectives Achieved", value = submission.objectivesAchieved)
                            if (submission.missingDamagedNotes.isNotEmpty()) {
                                ProfileReviewRow(
                                    label = "Missing / Damaged", 
                                    value = submission.missingDamagedNotes,
                                    valueColor = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDelete,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete record")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Delete Log", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// SUPPORTING STYLED SUB-COMPONENTS
// ==========================================
@Composable
fun CompletionIndicatorPill(label: String, completed: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (completed) Icons.Default.CheckCircle else Icons.Default.Warning,
                contentDescription = null,
                tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun ChecklistCategoryDetails(
    title: String,
    completed: Boolean,
    tickedCount: Int,
    totalCount: Int,
    notes: String,
    extraChildren: @Composable ColumnScope.() -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "$tickedCount/$totalCount items ticked",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
        Text(
            text = if (completed) "Status: Ready & Confirmed" else "Status: NOT Saved/Confirmed",
            style = MaterialTheme.typography.bodySmall,
            color = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Bold
        )

        if (notes.isNotEmpty()) {
            Text(
                text = "Notes: $notes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        }
        extraChildren()
    }
}

@Composable
fun ProfileReviewRow(
    label: String, 
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.ifEmpty { "None" },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = valueColor),
            modifier = Modifier.weight(1.5f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun StatusReviewRow(title: String, subtitle: String, completed: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            )
        }

        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    if (completed) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (completed) Icons.Default.Check else Icons.Default.Warning,
                contentDescription = null,
                tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun HeaderSection(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        )
    }
}

@Composable
fun SectionSubheading(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier.padding(top = 8.dp)
    )
}

// ==========================================
// DROP DOWN AND PICKER COMPOSABLES
// ==========================================
@Composable
fun StemDropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = selectedValue.ifEmpty { "Select $label..." },
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = icon?.let { { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.primary) } },
            trailingIcon = {
                IconButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Open choices")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDialog = true },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                disabledBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                disabledTextColor = if (selectedValue.isNotEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                disabledLeadingIconColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp),
            enabled = false
        )

        if (showDialog) {
            Dialog(onDismissRequest = { showDialog = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "Select $label",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp)
                        ) {
                            items(options) { option ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onValueChange(option)
                                            showDialog = false
                                        }
                                        .padding(vertical = 12.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (option == selectedValue),
                                        onClick = {
                                            onValueChange(option)
                                            showDialog = false
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showDialog = false }) {
                                Text("Cancel", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StemDatePicker(
    label: String,
    selectedValue: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val parts = selectedValue.split("-")
    if (parts.size == 3) {
        val y = parts[0].toIntOrNull() ?: calendar.get(Calendar.YEAR)
        val m = (parts[1].toIntOrNull() ?: (calendar.get(Calendar.MONTH) + 1)) - 1
        val d = parts[2].toIntOrNull() ?: calendar.get(Calendar.DAY_OF_MONTH)
        calendar.set(y, m, d)
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, monthOfYear, dayOfMonth ->
            val formattedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, monthOfYear + 1, dayOfMonth)
            onValueChange(formattedDate)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    OutlinedTextField(
        value = selectedValue,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        trailingIcon = {
            IconButton(onClick = { datePickerDialog.show() }) {
                Icon(Icons.Default.Edit, contentDescription = "Pick Date", tint = MaterialTheme.colorScheme.primary)
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .clickable { datePickerDialog.show() },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
            disabledTextColor = MaterialTheme.colorScheme.onSurface,
            disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            disabledTrailingIconColor = MaterialTheme.colorScheme.primary,
            disabledLeadingIconColor = MaterialTheme.colorScheme.primary,
            disabledBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        ),
        shape = RoundedCornerShape(12.dp),
        enabled = false
    )
}

@Composable
fun StemChecklistItem(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (checked) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onCheckedChange(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (checked) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun StemConfirmationCheckbox(
    text: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.07f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (checked) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (checked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.weight(1f)
            )
            Checkbox(
                checked = checked,
                onCheckedChange = { onCheckedChange(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.secondary,
                    uncheckedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
            )
        }
    }
}
