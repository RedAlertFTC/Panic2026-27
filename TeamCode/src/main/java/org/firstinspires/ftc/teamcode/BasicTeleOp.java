package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;
@TeleOp(name="Basic: BasicTele0p", group="Basic TeleOp")
public class BasicTeleOp extends LinearOpMode {

    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;
    private DcMotor IntakeMotor = null;

    private DcMotor OutakeMotor = null;

    private boolean OmotorOn = false;

    private boolean OlastButtonState = false;

    private boolean motorOn = false;

    private double OutputRunSpeed = 0.5;
    private boolean lastInputButtonState = false;
    private boolean lastSpeedIncreaseButtonState = false;
    private boolean lastSpeedDecreaseButtonState = false;

    @Override
    public void runOpMode() {

        IntakeMotor = hardwareMap.get(DcMotor.class, "Intake Motor");
        IntakeMotor.setDirection(DcMotor.Direction.FORWARD);
        IntakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        OutakeMotor = hardwareMap.get(DcMotor.class, "OutakeMotor");
        OutakeMotor.setDirection(DcMotor.Direction.FORWARD);
        OutakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Initialized. Awaiting Start...");
        telemetry.update();

        waitForStart();


        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, "front_left_drive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive");
        backRightDrive = hardwareMap.get(DcMotor.class, "back_right_drive");

        // ########################################################################################
        // !!!            IMPORTANT Drive Information. Test your motor directions.            !!!!!
        // ########################################################################################
        // Most robots need the motors on one side to be reversed to drive forward.
        // The motor reversals shown here are for a "direct drive" robot (the wheels turn the same direction as the motor shaft)
        // If your robot has additional gear reductions or uses a right-angled drive, it's important to ensure
        // that your motors are turning in the correct direction.  So, start out with the reversals here, BUT
        // when you first test your robot, push the left joystick forward and observe the direction the wheels turn.
        // Reverse the direction (flip FORWARD <-> REVERSE ) of any wheel that runs backward
        // Keep testing until ALL the wheels move the robot forward when you push the left joystick forward.
        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double max;

            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial   = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral =  gamepad1.left_stick_x;
            double yaw     =  gamepad1.right_stick_x;

            // Combine the joystick requests for each axis-motion to determine each wheel's power.
            // Set up a variable for each drive wheel to save the power level for telemetry.
            double frontLeftPower  = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower   = axial - lateral + yaw;
            double backRightPower  = axial + lateral - yaw;

            // Normalize the values so no wheel power exceeds 100%
            // This ensures that the robot maintains the desired motion.
            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower  /= max;
                frontRightPower /= max;
                backLeftPower   /= max;
                backRightPower  /= max;
            }
            //currentInputButtonState and OcurrentButtonState are VARIABLES, NOT FUNCTIONS
            //They MUST be labeled differently to avoid code lines interfering with each other

            boolean currentInputButtonState = gamepad1.x;
            if (currentInputButtonState && !lastInputButtonState) {
                motorOn = !motorOn;
            }

            lastInputButtonState = currentInputButtonState;

            if (motorOn) {
                IntakeMotor.setPower(0.5);
            } else {
                IntakeMotor.setPower(0.0);
            }

            telemetry.addData("Button X State", currentInputButtonState);
            telemetry.addData("Motor Toggle State", motorOn ? "Running" : "STOPPED");
            telemetry.addData("Motor Power", IntakeMotor.getPower());
            telemetry.update();

            boolean OcurrentButtonState = gamepad1.y;

            if(OcurrentButtonState && !OlastButtonState) {

                OmotorOn = !OmotorOn;
            }

            OlastButtonState = OcurrentButtonState;

            if (OmotorOn) {
                OutakeMotor.setPower(OutputRunSpeed);
            } else {
                OutakeMotor.setPower(0.0);
            }

            telemetry.addData("Button Y State", OcurrentButtonState);
            telemetry.addData("Motor Toggle State", OmotorOn ? "Running" : "STOPPED");
            telemetry.addData("Motor Power", OutakeMotor.getPower());
            telemetry.update();

            boolean currentOutputSpeedIncreaseButtonState = gamepad1.right_trigger_pressed;
            boolean currentOutputSpeedDecreaseButtonState = gamepad1.left_trigger_pressed;
            if(currentOutputSpeedIncreaseButtonState && !lastSpeedIncreaseButtonState) {
                OutputRunSpeed += 0.05;
            }
            if(currentOutputSpeedDecreaseButtonState && !lastSpeedDecreaseButtonState) {
                OutputRunSpeed -= 0.05;
            }
            lastSpeedDecreaseButtonState = currentOutputSpeedDecreaseButtonState;
            lastSpeedIncreaseButtonState = currentOutputSpeedIncreaseButtonState;





            // Send calculated power to wheels
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.update();
        }
    }

}
