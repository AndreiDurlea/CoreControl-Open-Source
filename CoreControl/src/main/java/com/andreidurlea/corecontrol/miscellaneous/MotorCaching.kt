@file:JvmName("Caching")

package com.andreidurlea.corecontrol.miscellaneous

import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.Servo

var DcMotor.cachingPower : Double
    get() = this.power
    set(value) {
        if (this.power !in (value - 0.009)..(value + 0.009)) {
            this.power = value
        }
        else if(value == 0.0){
            this.power = 0.0
        }
    }

var DcMotorEx.cachingPower : Double
    get() = this.power
    set(value) {
        if (this.power !in (value - 0.009)..(value + 0.009)) {
            this.power = value
        }
        else if(value == 0.0){
            this.power = 0.0
        }
    }

var Servo.cachingPosition : Double
    get() = this.position
    set(value) {
        if (this.position !in (value - 0.0009)..(value + 0.0009)) {
            this.position = value
        }
    }

var CRServo.cachingPower : Double
    get() = this.power
    set(value) {
        if (this.power !in (value - 0.009)..(value + 0.009)) {
            this.power = value
        }
        else if(value == 0.0){
            this.power = 0.0
        }
    }
