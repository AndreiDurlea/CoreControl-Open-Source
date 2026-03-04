package org.firstinspires.ftc.teamcode.demo

import com.andreidurlea.corecontrol.commandsFeature.inParallel
import com.andreidurlea.corecontrol.commandsFeature.instantly
import com.andreidurlea.corecontrol.commandsFeature.lifecycle
import com.andreidurlea.corecontrol.commandsFeature.sequentially
import com.andreidurlea.corecontrol.commandsFeature.withTiming

val DemoCommand = sequentially(
    inParallel(
        lifecycle(),
        lifecycle(), // do something
        withTiming(250), // do something with timing
        instantly({})
    ),
    sequentially(
        sequentially(
            instantly({}),
            instantly({}),
            withTiming(600),
        )
    )
)