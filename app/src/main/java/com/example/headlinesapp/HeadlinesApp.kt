package com.example.headlinesapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The base [Application] class for the project.
 *
 * Annotated with [@HiltAndroidApp] to kick off Hilt's code generation,
 * which acts as the parent container for dependency injection across the entire app.
 */
@HiltAndroidApp
class HeadlinesApp : Application()
