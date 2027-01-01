package com.beautifulmorning.alarm

import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow

val clockTicks = flow {
    while (true) {
        emit(ZonedDateTime.now())
        delay(1000)
    }
}
