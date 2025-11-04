package com.putri.post5.util

import java.util.concurrent.Executor
import java.util.concurrent.Executors

class AppExecutor(
    val diskIO: Executor = Executors.newSingleThreadExecutor()
)
