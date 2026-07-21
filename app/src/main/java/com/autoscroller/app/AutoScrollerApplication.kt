package com.autoscroller.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class annotated for Hilt dependency injection.
 *
 * [HiltAndroidApp] triggers Hilt's code generation, including a base
 * class for the application that serves as the parent container for
 * all dependency injection.
 */
@HiltAndroidApp
class AutoScrollerApplication : Application()
