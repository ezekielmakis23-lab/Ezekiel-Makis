package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ResumeProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviewScreen(
    viewModel: ResumeViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentProfile by viewModel.currentProfile.collectAsState()
    val context = LocalContext.current

    if (currentProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val profile = currentProfile!!
    val accentColor = remember(profile.themeColorHex) {
        try {
            Color(android.graphics.Color.parseColor(profile.themeColorHex))
        } catch (e: Exception) {
            Color(0xFF1E3A8A) // Default Navy
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resume Preview") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            copyToClipboard(context, compileMarkdown(profile))
                        },
                        modifier = Modifier.testTag("copy_cv_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Markdown Text")
                    }
                    IconButton(
                        onClick = {
                            shareResumeText(context, compileMarkdown(profile))
                        },
                        modifier = Modifier.testTag("share_cv_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Text")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            // Live styling configuration bar
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        "Quick Customizer",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Live layout selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val layouts = listOf("MODERN", "CREATIVE", "CLASSIC")
                        layouts.forEach { layout ->
                            val isSelected = profile.templateType == layout
                            OutlinedButton(
                                onClick = {
                                    viewModel.updateCurrentProfile(profile.copy(templateType = layout))
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(layout, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Live color accent selector
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(resumeThemes) { (colorHex, name) ->
                            val isSelected = profile.themeColorHex.equals(colorHex, ignoreCase = true)
                            val themeColor = Color(android.graphics.Color.parseColor(colorHex))
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(themeColor)
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        viewModel.updateCurrentProfile(profile.copy(themeColorHex = colorHex))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        // Render CV Paper Canvas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF1F5F9)) // Warm neutral paper background
                .padding(12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            // Paper Card Sheet
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    when (profile.templateType) {
                        "MODERN" -> ModernTemplate(profile, accentColor)
                        "CREATIVE" -> CreativeTemplate(profile, accentColor)
                        else -> ClassicTemplate(profile, accentColor)
                    }
                }
            }
        }
    }
}

// ================= MODERN TEMPLATE =================
@Composable
fun ModernTemplate(profile: ResumeProfile, accent: Color) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Title block
        Text(
            text = profile.fullName.ifBlank { "YOUR NAME" },
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = accent
        )
        
        if (profile.professionalTitle.isNotBlank()) {
            Text(
                text = profile.professionalTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Divider(color = accent, thickness = 3.dp)
        Spacer(modifier = Modifier.height(10.dp))

        // Personal Info bar
        val contactDetails = listOfNotNull(
            profile.email.takeIf { it.isNotBlank() },
            profile.phone.takeIf { it.isNotBlank() },
            profile.location.takeIf { it.isNotBlank() },
            profile.website.takeIf { it.isNotBlank() }
        )
        if (contactDetails.isNotEmpty()) {
            Text(
                text = contactDetails.joinToString("  •  "),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth()
            )
        }

        val socialDetails = listOfNotNull(
            profile.linkedin.takeIf { it.isNotBlank() }?.let { "LinkedIn: $it" },
            profile.github.takeIf { it.isNotBlank() }?.let { "GitHub: $it" }
        )
        if (socialDetails.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = socialDetails.joinToString("  |  "),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Professional Summary
        if (profile.summary.isNotBlank()) {
            SectionTitleModern("Professional Summary", accent)
            Text(
                text = profile.summary,
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray,
                lineHeight = 20.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }

        // Work Experience
        if (profile.experiences.isNotEmpty()) {
            SectionTitleModern("Work Experience", accent)
            profile.experiences.forEach { exp ->
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${exp.role} - ${exp.company}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                        Text(
                            text = "${exp.startDate} - ${exp.endDate}",
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    if (exp.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = exp.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Education
        if (profile.educations.isNotEmpty()) {
            SectionTitleModern("Education", accent)
            profile.educations.forEach { edu ->
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${edu.degree} in ${edu.fieldOfStudy}",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                        Text(
                            text = "${edu.startDate} - ${edu.endDate}",
                            fontWeight = FontWeight.Medium,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    Text(
                        text = edu.institution,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent
                    )
                    if (edu.details.isNotBlank()) {
                        Text(
                            text = edu.details,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        // Projects
        if (profile.projects.isNotEmpty()) {
            SectionTitleModern("Projects", accent)
            profile.projects.forEach { proj ->
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    Text(
                        text = proj.name,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Black
                    )
                    if (proj.role.isNotBlank()) {
                        Text(
                            text = "Role: ${proj.role}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                    }
                    if (proj.technologies.isNotBlank()) {
                        Text(
                            text = "Technologies: ${proj.technologies}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.DarkGray
                        )
                    }
                    if (proj.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = proj.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray,
                            lineHeight = 18.sp
                        )
                    }
                    if (proj.link.isNotBlank()) {
                        Text(
                            text = proj.link,
                            style = MaterialTheme.typography.bodySmall,
                            color = accent
                        )
                    }
                }
            }
        }

        // Skills
        if (profile.skills.isNotEmpty()) {
            SectionTitleModern("Skills", accent)
            val skillNames = profile.skills.map { "${it.name} (${it.level})" }
            Text(
                text = skillNames.joinToString(", "),
                style = MaterialTheme.typography.bodySmall,
                color = Color.DarkGray,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun SectionTitleModern(title: String, accent: Color) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = title.uppercase(),
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            letterSpacing = 1.sp
        )
        Divider(color = accent.copy(alpha = 0.3f), thickness = 1.dp)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

// ================= CREATIVE TEMPLATE =================
@Composable
fun CreativeTemplate(profile: ResumeProfile, accent: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Sidebar (35% width)
        Column(
            modifier = Modifier
                .weight(0.35f)
                .background(accent.copy(alpha = 0.05f))
                .padding(12.dp)
        ) {
            // Personal header
            Text(
                text = profile.fullName.ifBlank { "YOUR NAME" },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                lineHeight = 22.sp
            )
            if (profile.professionalTitle.isNotBlank()) {
                Text(
                    text = profile.professionalTitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.DarkGray,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Contact Info
            Text("CONTACT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent, letterSpacing = 1.sp)
            Divider(color = accent, thickness = 1.5.dp, modifier = Modifier.padding(vertical = 4.dp))
            
            ContactItemCreative("Email", profile.email)
            ContactItemCreative("Phone", profile.phone)
            ContactItemCreative("Location", profile.location)
            ContactItemCreative("Website", profile.website)
            ContactItemCreative("LinkedIn", profile.linkedin)
            ContactItemCreative("GitHub", profile.github)

            Spacer(modifier = Modifier.height(16.dp))

            // Skills Section
            if (profile.skills.isNotEmpty()) {
                Text("SKILLS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent, letterSpacing = 1.sp)
                Divider(color = accent, thickness = 1.5.dp, modifier = Modifier.padding(vertical = 4.dp))
                
                profile.skills.forEach { skill ->
                    Column(modifier = Modifier.padding(bottom = 6.dp)) {
                        Text(skill.name, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                        Text(skill.level, fontSize = 9.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Main body (65% width)
        Column(modifier = Modifier.weight(0.65f)) {
            // Summary
            if (profile.summary.isNotBlank()) {
                SectionTitleCreative("Summary", accent)
                Text(
                    text = profile.summary,
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            // Experience
            if (profile.experiences.isNotEmpty()) {
                SectionTitleCreative("Experience", accent)
                profile.experiences.forEach { exp ->
                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(
                            text = exp.role,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "${exp.company}  |  ${exp.startDate} - ${exp.endDate}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                        if (exp.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = exp.description,
                                fontSize = 10.sp,
                                color = Color.DarkGray,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }

            // Education
            if (profile.educations.isNotEmpty()) {
                SectionTitleCreative("Education", accent)
                profile.educations.forEach { edu ->
                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(
                            text = "${edu.degree} in ${edu.fieldOfStudy}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "${edu.institution}  |  ${edu.startDate} - ${edu.endDate}",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        if (edu.details.isNotBlank()) {
                            Text(
                                text = edu.details,
                                fontSize = 10.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            // Projects
            if (profile.projects.isNotEmpty()) {
                SectionTitleCreative("Projects", accent)
                profile.projects.forEach { proj ->
                    Column(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(
                            text = proj.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                        if (proj.technologies.isNotBlank()) {
                            Text(
                                text = "Tech: ${proj.technologies}",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium,
                                color = accent
                            )
                        }
                        if (proj.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = proj.description,
                                fontSize = 10.sp,
                                color = Color.DarkGray,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactItemCreative(label: String, value: String) {
    if (value.isNotBlank()) {
        Column(modifier = Modifier.padding(bottom = 6.dp)) {
            Text(label.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Text(value, fontSize = 10.sp, color = Color.DarkGray, maxLines = 1)
        }
    }
}

@Composable
fun SectionTitleCreative(title: String, accent: Color) {
    Column(modifier = Modifier.padding(bottom = 6.dp)) {
        Text(
            text = title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            letterSpacing = 1.sp
        )
        Divider(color = accent, thickness = 1.dp)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

// ================= CLASSIC TEMPLATE =================
@Composable
fun ClassicTemplate(profile: ResumeProfile, accent: Color) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Central Header
        Text(
            text = profile.fullName.ifBlank { "YOUR NAME" }.uppercase(),
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Serif,
            color = Color.Black,
            textAlign = TextAlign.Center
        )
        
        if (profile.professionalTitle.isNotBlank()) {
            Text(
                text = profile.professionalTitle.uppercase(),
                fontSize = 13.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium,
                color = accent,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bullet contact bar
        val contactList = listOfNotNull(
            profile.email.takeIf { it.isNotBlank() },
            profile.phone.takeIf { it.isNotBlank() },
            profile.location.takeIf { it.isNotBlank() },
            profile.website.takeIf { it.isNotBlank() }
        )
        if (contactList.isNotEmpty()) {
            Text(
                text = contactList.joinToString("  |  "),
                fontSize = 10.sp,
                fontFamily = FontFamily.Serif,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
        }

        val socialList = listOfNotNull(
            profile.linkedin.takeIf { it.isNotBlank() }?.let { "LinkedIn: $it" },
            profile.github.takeIf { it.isNotBlank() }?.let { "GitHub: $it" }
        )
        if (socialList.isNotEmpty()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = socialList.joinToString("  •  "),
                fontSize = 10.sp,
                fontFamily = FontFamily.Serif,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = Color.Black, thickness = 1.dp)
        Spacer(modifier = Modifier.height(14.dp))

        // Summary
        if (profile.summary.isNotBlank()) {
            SectionTitleClassic("Professional Summary")
            Text(
                text = profile.summary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif,
                color = Color.Black,
                lineHeight = 17.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        // Experience
        if (profile.experiences.isNotEmpty()) {
            SectionTitleClassic("Experience History")
            profile.experiences.forEach { exp ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${exp.role} at ${exp.company}",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "${exp.startDate} - ${exp.endDate}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            color = Color.Black
                        )
                    }
                    if (exp.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = exp.description,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color.DarkGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Education
        if (profile.educations.isNotEmpty()) {
            SectionTitleClassic("Education Details")
            profile.educations.forEach { edu ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${edu.degree} in ${edu.fieldOfStudy}",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            color = Color.Black
                        )
                        Text(
                            text = "${edu.startDate} - ${edu.endDate}",
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            color = Color.Black
                        )
                    }
                    Text(
                        text = edu.institution,
                        fontFamily = FontFamily.Serif,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray
                    )
                    if (edu.details.isNotBlank()) {
                        Text(
                            text = edu.details,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }

        // Projects
        if (profile.projects.isNotEmpty()) {
            SectionTitleClassic("Technical Projects")
            profile.projects.forEach { proj ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    Text(
                        text = proj.name,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 11.sp,
                        color = Color.Black
                    )
                    if (proj.role.isNotBlank()) {
                        Text(
                            text = "Role: ${proj.role}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color.DarkGray
                        )
                    }
                    if (proj.technologies.isNotBlank()) {
                        Text(
                            text = "Technologies: ${proj.technologies}",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color.DarkGray
                        )
                    }
                    if (proj.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = proj.description,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color.DarkGray,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Skills
        if (profile.skills.isNotEmpty()) {
            SectionTitleClassic("Skills Profile")
            val skillsText = profile.skills.joinToString(", ") { "${it.name} (${it.level})" }
            Text(
                text = skillsText,
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SectionTitleClassic(title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif,
            color = Color.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )
        Divider(color = Color.Black, thickness = 0.5.dp)
        Spacer(modifier = Modifier.height(4.dp))
    }
}

// ================= EXPORT & UTILITY HELPERS =================
fun compileMarkdown(profile: ResumeProfile): String {
    val sb = StringBuilder()
    sb.append("# ${profile.fullName.ifBlank { "YOUR NAME" }}\n")
    if (profile.professionalTitle.isNotBlank()) {
        sb.append("## ${profile.professionalTitle}\n")
    }
    sb.append("\n")

    val contactDetails = listOfNotNull(
        profile.email.takeIf { it.isNotBlank() }?.let { "Email: $it" },
        profile.phone.takeIf { it.isNotBlank() }?.let { "Phone: $it" },
        profile.location.takeIf { it.isNotBlank() }?.let { "Location: $it" },
        profile.website.takeIf { it.isNotBlank() }?.let { "Website: $it" }
    )
    if (contactDetails.isNotEmpty()) {
        sb.append(contactDetails.joinToString("  |  ")).append("\n")
    }

    val socialDetails = listOfNotNull(
        profile.linkedin.takeIf { it.isNotBlank() }?.let { "LinkedIn: $it" },
        profile.github.takeIf { it.isNotBlank() }?.let { "GitHub: $it" }
    )
    if (socialDetails.isNotEmpty()) {
        sb.append(socialDetails.joinToString("  |  ")).append("\n")
    }
    
    sb.append("\n---\n\n")

    if (profile.summary.isNotBlank()) {
        sb.append("### Professional Summary\n")
        sb.append(profile.summary).append("\n\n")
    }

    if (profile.experiences.isNotEmpty()) {
        sb.append("### Work Experience\n")
        profile.experiences.forEach { exp ->
            sb.append("**${exp.role}**  |  *${exp.company}*  (${exp.startDate} - ${exp.endDate})\n")
            if (exp.description.isNotBlank()) {
                sb.append("${exp.description}\n")
            }
            sb.append("\n")
        }
    }

    if (profile.educations.isNotEmpty()) {
        sb.append("### Education\n")
        profile.educations.forEach { edu ->
            sb.append("**${edu.degree} in ${edu.fieldOfStudy}**  |  *${edu.institution}*  (${edu.startDate} - ${edu.endDate})\n")
            if (edu.details.isNotBlank()) {
                sb.append("${edu.details}\n")
            }
            sb.append("\n")
        }
    }

    if (profile.projects.isNotEmpty()) {
        sb.append("### Projects\n")
        profile.projects.forEach { proj ->
            sb.append("**${proj.name}**\n")
            if (proj.role.isNotBlank()) sb.append("*Role: ${proj.role}*\n")
            if (proj.technologies.isNotBlank()) sb.append("*Tech Stack: ${proj.technologies}*\n")
            if (proj.description.isNotBlank()) sb.append("${proj.description}\n")
            if (proj.link.isNotBlank()) sb.append("Link: ${proj.link}\n")
            sb.append("\n")
        }
    }

    if (profile.skills.isNotEmpty()) {
        sb.append("### Skills\n")
        val skillsText = profile.skills.joinToString(", ") { "${it.name} (${it.level})" }
        sb.append(skillsText).append("\n")
    }

    return sb.toString()
}

fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("Copied CV Text", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied formatted markdown CV text to clipboard!", Toast.LENGTH_SHORT).show()
}

fun shareResumeText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "My Curriculum Vitae / Resume")
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share Resume via"))
}
