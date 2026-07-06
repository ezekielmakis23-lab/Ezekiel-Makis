package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.example.data.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentProfile by viewModel.currentProfile.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsState()
    val suggestedSkills by viewModel.suggestedSkills.collectAsState()
    
    val context = LocalContext.current

    // Display AI Error Toast
    LaunchedEffect(aiErrorMessage) {
        aiErrorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearAIError()
        }
    }

    if (currentProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val profile = currentProfile!!
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Info", "Summary", "Experience", "Education", "Projects", "Skills")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        profile.profileName.ifBlank { "Edit Resume" },
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.saveCurrentProfile()
                            Toast.makeText(context, "Changes Saved!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("save_profile_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                    }
                    IconButton(onClick = {
                        viewModel.saveCurrentProfile()
                        onPreview()
                    }) {
                        Icon(Icons.Default.Visibility, contentDescription = "Preview")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // AI Working Indicator
            AnimatedVisibility(visible = isGenerating) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                            .padding(vertical = 4.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "AI Assistant is working...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Scrollable Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 16.dp,
                divider = { Divider() }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTab) {
                    0 -> InfoTab(profile = profile, onUpdate = { viewModel.updateCurrentProfile(it) })
                    1 -> SummaryTab(profile = profile, onUpdate = { viewModel.updateCurrentProfile(it) }, onPolish = { viewModel.polishSummary() })
                    2 -> ExperienceTab(profile = profile, viewModel = viewModel, onUpdate = { viewModel.updateCurrentProfile(it) })
                    3 -> EducationTab(profile = profile, onUpdate = { viewModel.updateCurrentProfile(it) })
                    4 -> ProjectsTab(profile = profile, onUpdate = { viewModel.updateCurrentProfile(it) })
                    5 -> SkillsTab(
                        profile = profile,
                        suggestedSkills = suggestedSkills,
                        onUpdate = { viewModel.updateCurrentProfile(it) },
                        onSuggest = { viewModel.fetchSkillSuggestions() }
                    )
                }
            }
        }
    }
}

// Color theme selector helper options
val resumeThemes = listOf(
    "#1E3A8A" to "Classic Navy",
    "#0D9488" to "Teal Mint",
    "#BE123C" to "Burgundy Rose",
    "#F97316" to "Copper Gold",
    "#1E293B" to "Slate Charcoal",
    "#15803D" to "Forest Green"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoTab(
    profile: ResumeProfile,
    onUpdate: (ResumeProfile) -> Unit
) {
    var expandedTemplate by remember { mutableStateOf(false) }
    val templates = listOf("MODERN", "CREATIVE", "CLASSIC")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Profile Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            OutlinedTextField(
                value = profile.profileName,
                onValueChange = { onUpdate(profile.copy(profileName = it)) },
                label = { Text("Resume Title (e.g. Android Engineer)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            ExposedDropdownMenuBox(
                expanded = expandedTemplate,
                onExpandedChange = { expandedTemplate = it },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = profile.templateType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Resume Layout Template") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTemplate) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandedTemplate,
                    onDismissRequest = { expandedTemplate = false }
                ) {
                    templates.forEach { temp ->
                        DropdownMenuItem(
                            text = { Text(temp) },
                            onClick = {
                                onUpdate(profile.copy(templateType = temp))
                                expandedTemplate = false
                            }
                        )
                    }
                }
            }
        }

        item {
            Text(
                "Accent Theme Color",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(resumeThemes) { (colorHex, name) ->
                    val isSelected = profile.themeColorHex.equals(colorHex, ignoreCase = true)
                    val themeColor = Color(android.graphics.Color.parseColor(colorHex))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(themeColor)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onUpdate(profile.copy(themeColorHex = colorHex)) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                "Personal Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            OutlinedTextField(
                value = profile.fullName,
                onValueChange = { onUpdate(profile.copy(fullName = it)) },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.professionalTitle,
                onValueChange = { onUpdate(profile.copy(professionalTitle = it)) },
                label = { Text("Professional/Job Title (e.g. Senior Software Engineer)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.email,
                onValueChange = { onUpdate(profile.copy(email = it)) },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.phone,
                onValueChange = { onUpdate(profile.copy(phone = it)) },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.location,
                onValueChange = { onUpdate(profile.copy(location = it)) },
                label = { Text("Location (e.g. New York, NY)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.website,
                onValueChange = { onUpdate(profile.copy(website = it)) },
                label = { Text("Personal Website Link") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.linkedin,
                onValueChange = { onUpdate(profile.copy(linkedin = it)) },
                label = { Text("LinkedIn URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = profile.github,
                onValueChange = { onUpdate(profile.copy(github = it)) },
                label = { Text("GitHub URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
fun SummaryTab(
    profile: ResumeProfile,
    onUpdate: (ResumeProfile) -> Unit,
    onPolish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Professional Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Button(
                onClick = onPolish,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("ai_polish_summary_button")
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("AI Polish summary")
            }
        }

        Text(
            "Write a short, engaging description of your expertise, achievements, and career goals. AI Polish will use Gemini to rewrite it into professional phrasing.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = profile.summary,
            onValueChange = { onUpdate(profile.copy(summary = it)) },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            placeholder = { Text("e.g. Action-oriented Software Engineer with 5+ years of experience building high-performance mobile apps...") },
            minLines = 8,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun ExperienceTab(
    profile: ResumeProfile,
    viewModel: ResumeViewModel,
    onUpdate: (ResumeProfile) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Work Experience",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_experience_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Job")
            }
        }

        if (profile.experiences.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No work experience added yet.\nPress 'Add Job' to document your career history.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(profile.experiences) { index, exp ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        exp.role,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        exp.company,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "${exp.startDate} - ${exp.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                
                                Row {
                                    IconButton(onClick = { editingIndex = index }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = profile.experiences.toMutableList()
                                            updated.removeAt(index)
                                            onUpdate(profile.copy(experiences = updated))
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            if (exp.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    exp.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Job Experience Dialog
    if (showAddDialog) {
        ExperienceFormDialog(
            experience = WorkExperience(),
            onDismiss = { showAddDialog = false },
            onSave = { exp ->
                val updated = profile.experiences.toMutableList()
                updated.add(exp)
                onUpdate(profile.copy(experiences = updated))
                showAddDialog = false
            },
            onPolishAI = null // For new ones, let them input and save first, then polish in edit mode
        )
    }

    // Edit Job Experience Dialog
    editingIndex?.let { index ->
        val exp = profile.experiences[index]
        ExperienceFormDialog(
            experience = exp,
            onDismiss = { editingIndex = null },
            onSave = { updatedExp ->
                val updated = profile.experiences.toMutableList()
                updated[index] = updatedExp
                onUpdate(profile.copy(experiences = updated))
                editingIndex = null
            },
            onPolishAI = { desc ->
                // Temp update description and invoke viewmodel polishing on index
                val updatedList = profile.experiences.toMutableList()
                updatedList[index] = exp.copy(description = desc)
                viewModel.updateCurrentProfile(profile.copy(experiences = updatedList))
                viewModel.polishExperienceDescription(index)
                editingIndex = null
            }
        )
    }
}

@Composable
fun ExperienceFormDialog(
    experience: WorkExperience,
    onDismiss: () -> Unit,
    onSave: (WorkExperience) -> Unit,
    onPolishAI: ((String) -> Unit)?
) {
    var role by remember { mutableStateOf(experience.role) }
    var company by remember { mutableStateOf(experience.company) }
    var startDate by remember { mutableStateOf(experience.startDate) }
    var endDate by remember { mutableStateOf(experience.endDate) }
    var description by remember { mutableStateOf(experience.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (experience.role.isBlank()) "Add Work Experience" else "Edit Work Experience") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Role / Job Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = company,
                        onValueChange = { company = it },
                        label = { Text("Company / Organization") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startDate,
                            onValueChange = { startDate = it },
                            label = { Text("Start Date") },
                            placeholder = { Text("MM/YYYY") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = endDate,
                            onValueChange = { endDate = it },
                            label = { Text("End Date") },
                            placeholder = { Text("MM/YYYY or Present") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Job Description") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        placeholder = { Text("Describe tasks, technologies used, achievements...") }
                    )
                }
                
                if (onPolishAI != null) {
                    item {
                        Button(
                            onClick = { onPolishAI(description) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Polish Description with AI")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        WorkExperience(
                            company = company,
                            role = role,
                            startDate = startDate,
                            endDate = endDate,
                            description = description
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EducationTab(
    profile: ResumeProfile,
    onUpdate: (ResumeProfile) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Education",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_education_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Education")
            }
        }

        if (profile.educations.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No education details added yet.\nPress 'Add Education' to record your credentials.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(profile.educations) { index, edu ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${edu.degree} in ${edu.fieldOfStudy}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        edu.institution,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "${edu.startDate} - ${edu.endDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                
                                Row {
                                    IconButton(onClick = { editingIndex = index }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = profile.educations.toMutableList()
                                            updated.removeAt(index)
                                            onUpdate(profile.copy(educations = updated))
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            if (edu.details.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    edu.details,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Education Dialog
    if (showAddDialog) {
        EducationFormDialog(
            education = Education(),
            onDismiss = { showAddDialog = false },
            onSave = { edu ->
                val updated = profile.educations.toMutableList()
                updated.add(edu)
                onUpdate(profile.copy(educations = updated))
                showAddDialog = false
            }
        )
    }

    // Edit Education Dialog
    editingIndex?.let { index ->
        EducationFormDialog(
            education = profile.educations[index],
            onDismiss = { editingIndex = null },
            onSave = { updatedEdu ->
                val updated = profile.educations.toMutableList()
                updated[index] = updatedEdu
                onUpdate(profile.copy(educations = updated))
                editingIndex = null
            }
        )
    }
}

@Composable
fun EducationFormDialog(
    education: Education,
    onDismiss: () -> Unit,
    onSave: (Education) -> Unit
) {
    var institution by remember { mutableStateOf(education.institution) }
    var degree by remember { mutableStateOf(education.degree) }
    var fieldOfStudy by remember { mutableStateOf(education.fieldOfStudy) }
    var startDate by remember { mutableStateOf(education.startDate) }
    var endDate by remember { mutableStateOf(education.endDate) }
    var details by remember { mutableStateOf(education.details) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (education.degree.isBlank()) "Add Education" else "Edit Education") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = institution,
                    onValueChange = { institution = it },
                    label = { Text("School / Institution") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = degree,
                    onValueChange = { degree = it },
                    label = { Text("Degree / Certificate (e.g. BS)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fieldOfStudy,
                    onValueChange = { fieldOfStudy = it },
                    label = { Text("Field of Study (e.g. Computer Science)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start Date") },
                        placeholder = { Text("YYYY") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("Graduation Date") },
                        placeholder = { Text("YYYY") },
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Additional Details (GPA, Honors, etc.)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        Education(
                            institution = institution,
                            degree = degree,
                            fieldOfStudy = fieldOfStudy,
                            startDate = startDate,
                            endDate = endDate,
                            details = details
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ProjectsTab(
    profile: ResumeProfile,
    onUpdate: (ResumeProfile) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Personal Projects",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_project_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Project")
            }
        }

        if (profile.projects.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No projects added yet.\nPress 'Add Project' to showcase your portfolio work.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(profile.projects) { index, proj ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        proj.name,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    if (proj.role.isNotBlank()) {
                                        Text(
                                            "Role: ${proj.role}",
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                
                                Row {
                                    IconButton(onClick = { editingIndex = index }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(
                                        onClick = {
                                            val updated = profile.projects.toMutableList()
                                            updated.removeAt(index)
                                            onUpdate(profile.copy(projects = updated))
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            if (proj.technologies.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Tech Stack: ${proj.technologies}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (proj.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    proj.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (proj.link.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Link: ${proj.link}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable { /* Trigger navigation or simply viewable */ }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Project Dialog
    if (showAddDialog) {
        ProjectFormDialog(
            project = Project(),
            onDismiss = { showAddDialog = false },
            onSave = { proj ->
                val updated = profile.projects.toMutableList()
                updated.add(proj)
                onUpdate(profile.copy(projects = updated))
                showAddDialog = false
            }
        )
    }

    // Edit Project Dialog
    editingIndex?.let { index ->
        ProjectFormDialog(
            project = profile.projects[index],
            onDismiss = { editingIndex = null },
            onSave = { updatedProj ->
                val updated = profile.projects.toMutableList()
                updated[index] = updatedProj
                onUpdate(profile.copy(projects = updated))
                editingIndex = null
            }
        )
    }
}

@Composable
fun ProjectFormDialog(
    project: Project,
    onDismiss: () -> Unit,
    onSave: (Project) -> Unit
) {
    var name by remember { mutableStateOf(project.name) }
    var role by remember { mutableStateOf(project.role) }
    var link by remember { mutableStateOf(project.link) }
    var technologies by remember { mutableStateOf(project.technologies) }
    var description by remember { mutableStateOf(project.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (project.name.isBlank()) "Add Project" else "Edit Project") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Your Role (e.g. Lead Dev)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Project Link / GitHub") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = technologies,
                    onValueChange = { technologies = it },
                    label = { Text("Technologies Used (comma separated)") },
                    placeholder = { Text("e.g. Kotlin, Compose, Room") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        Project(
                            name = name,
                            role = role,
                            link = link,
                            technologies = technologies,
                            description = description
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillsTab(
    profile: ResumeProfile,
    suggestedSkills: List<String>,
    onUpdate: (ResumeProfile) -> Unit,
    onSuggest: () -> Unit
) {
    var skillName by remember { mutableStateOf("") }
    var skillLevel by remember { mutableStateOf("Intermediate") }
    
    val levels = listOf("Beginner", "Intermediate", "Expert")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "Core Skills",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name (e.g. Kotlin)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                
                Button(
                    onClick = {
                        if (skillName.isNotBlank()) {
                            val updated = profile.skills.toMutableList()
                            updated.add(Skill(name = skillName.trim(), level = skillLevel))
                            onUpdate(profile.copy(skills = updated))
                            skillName = ""
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .padding(bottom = 4.dp)
                        .testTag("add_skill_button")
                ) {
                    Text("Add")
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                levels.forEach { lvl ->
                    val isSelected = skillLevel == lvl
                    ElevatedFilterChip(
                        selected = isSelected,
                        onClick = { skillLevel = lvl },
                        label = { Text(lvl) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Text(
                "Your Skills (${profile.skills.size})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                profile.skills.forEach { skill ->
                    InputChip(
                        selected = true,
                        onClick = {},
                        label = { Text("${skill.name} (${skill.level})") },
                        trailingIcon = {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Delete skill",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        val updated = profile.skills.toMutableList()
                                        updated.remove(skill)
                                        onUpdate(profile.copy(skills = updated))
                                    }
                            )
                        }
                    )
                }
            }
        }

        // AI Skill Recommendations
        item {
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "AI Skill Recommendations",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        "Suggested core skills based on your job title",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                IconButton(
                    onClick = onSuggest,
                    modifier = Modifier.testTag("ai_suggest_skills_button")
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = "Fetch recommendations",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (suggestedSkills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    suggestedSkills.forEach { sug ->
                        SuggestionChip(
                            onClick = {
                                val updated = profile.skills.toMutableList()
                                updated.add(Skill(name = sug, level = "Intermediate"))
                                onUpdate(profile.copy(skills = updated))
                                // Remove from suggested list once added
                                val remaining = suggestedSkills.toMutableList()
                                remaining.remove(sug)
                                // Trigger state update
                                // We can let local state manage the remaining suggested skills
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(sug)
                                }
                            }
                        )
                    }
                }
            } else {
                Text(
                    "Tap the sparkles icon to analyze your Professional Title and automatically suggest essential industry skills with Gemini AI.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}
