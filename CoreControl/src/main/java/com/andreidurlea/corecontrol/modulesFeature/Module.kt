package com.andreidurlea.corecontrol.modulesFeature

import com.qualcomm.robotcore.hardware.HardwareMap

/**
 * [Module] is a class that serves as a base for creating various modules within the robot control
 * framework. It provides a structure for defining module-specific behavior interactions.
 *
 * A module can be anything from a single sensor or motor to a complex mechanism like a drivetrain
 * or an arm. Modules can manage other submodules, allowing for hierarchical organization
 * and management of robot systems.
 *
 * To define a module, simply extend this class and override the lifecycle methods to implement
 * your desired functionality.
 *
 * _**Java**_ example
 * ```java
 * public class MyModule extends Module {
 *     @Override
 *     public void onInit(HardwareMap hardwareMap) {
 *         // Initialize hardware here
 *         DcMotor motor = hardwareMap.get(DcMotor.class, "motor1");
 *         Servo servo = hardwareMap.get(Servo.class, "servo1");
 *
 *         // Additional setup code
 *         servo.setPosition(0.5);
 *     }
 *
 *     @Override
 *     public void onMainLoop() {
 *         // Main loop code here
 *         motor.setPower(1.0);
 *     }
 * }
 * ```
 * and register your module in an OpMode to have its lifecycle functions called automatically
 * ```java
 * public class MyOpMode extends CoreTeleOp(...) {
 *     private MyModule myModule;
 *
 *     @Override
 *     beforeInit() {
 *         myModule = new MyModule();
 *         addModule(myModule);
 *     }
 *     // Your module is now registered and its lifecycle methods will be called automatically
 *     (...)
 * }
 * ```
 *
 * _**Kotlin**_ example
 * ```kotlin
 * object MyModule : Module() {
 *     // Using an object to create a singleton module, so no need to register it in beforeInit()
 *     override fun onInit(hardwareMap: HardwareMap) {
 *         // Initialize hardware here
 *         val motor: DcMotor = hardwareMap.get(DcMotor::class.java, "motorName")
 *         val servo: Servo = hardwareMap.get(Servo::class.java, "servoName")
 *
 *         // Additional setup code
 *         servo.position = 0.5
 *     }
 *
 *     override fun onMainLoop() {
 *         // Main loop code here
 *         motor.power = 1.0
 *     }
 * }
 * ```
 * and register your module in an OpMode to have its lifecycle functions called automatically
 * ```kotlin
 * class MyOpMode : CoreTeleOp(MyModule, ...) { // pass the object as a parameter
 *     // Your module is now registered and its lifecycle methods will be called automatically
 *     (...)
 * }
 * ```
 *
 * A module has a defined lifecycle with methods that are called at specific times during the
 * robot's operation, automatically, just by including the module in a given OpMode. You can
 * override those to implement your own code. They are:
 * - [onInit(HardwareMap hardwareMap)][onInit]: Called once when the module is initialized. Use this
 * to set up hardware and initial configurations. You also have access to the
 * [hardwareMap][HardwareMap] here.
 * - [onInitLoop()][onInitLoop]: Called repeatedly while the OpMode is in the INIT phase. Use this
 * for any continuous checks or updates needed during initialization.
 * - [onStart()][onStart]: Called once when the OpMode is started. Use this to reset states or
 * prepare the module for active operation.
 * - [onMainLoop()][onMainLoop]: Called repeatedly while the OpMode is active. This is where the
 * main functionality of the module should be implemented.
 * - [onStop()][onStop]: Called once when the OpMode is stopped. Use this to safely shut down the
 * module and release resources.
 *
 * @param submodules Optional vararg of other modules to be registered under **_this module_**, as
 * its children (submodules). They will have their lifecycle methods called automatically at the
 * appropriate times, by only registering this parent module to an OpMode.
 *
 * @author Durly of ByteForce#19234
 * @version 1
 */
open class Module @JvmOverloads constructor(
    /**
     * Optional vararg of other modules to be registered under this module, as its children
     * (submodules). They will have their lifecycle methods called automatically at the appropriate
     * times, by only registering this parent module to an OpMode.
     *
     * @see com.andreidurlea.corecontrol.opModesFeature.CoreInternalOpMode
     */
    vararg submodules : CoreModule,
) : CoreModule() {

    // ---------------------------------------------------------------------------------------------
    // Properties
    // ---------------------------------------------------------------------------------------------

    override val submodules = submodules.toMutableList()
}