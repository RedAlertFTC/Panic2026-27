package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "Panic Autonomous", group = "Auto")
public class PanicAutonomousBlueTeam extends LinearOpMode {

    private DcMotor frontLeftDrive;
    private DcMotor backLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backRightDrive;

    @Override
    public void runOpMode() {
        // Hardware names must match your Robot Configuration exactly
        frontLeftDrive  = hardwareMap.get(DcMotor.class, "front_left_drive");
        backLeftDrive   = hardwareMap.get(DcMotor.class, "back_left_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "front_right_drive");
        backRightDrive  = hardwareMap.get(DcMotor.class, "back_right_drive");

        // If the robot drives backward, swap FORWARD and REVERSE here
        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        // Brake when power is 0 so the robot stops instead of coasting
        setZeroPowerBrake();

        telemetry.addData("Status", "Initialized - press Start");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // ---- Your autonomous path goes here ----

            // Drive forward for 0 seconds at 50% power
            drive(0.5, 0);

            // Turn right for 0 seconds
            turn(0.5,  0);

            // Strafe right for 0.75 seconds (mecanum wheels only)
            strafe(0.5, 750);

            // ----------------------------------------
        }

        stopDrive();
    }

    /** Positive power = forward, negative = backward. */
    private void drive(double power, long millis) {
        setDrivePower(power, power, power, power);
        waitMillis(millis);
        stopDrive();
    }

    /** Positive power = turn right (clockwise), negative = turn left. */
    private void turn(double power, long millis) {
        setDrivePower(power, power, -power, -power);
        waitMillis(millis);
        stopDrive();
    }

    /** Positive power = strafe right, negative = strafe left (mecanum only). */
    private void strafe(double power, long millis) {
        setDrivePower(power, -power, -power, power);
        waitMillis(millis);
        stopDrive();
    }

    private void setDrivePower(double fl, double bl, double fr, double br) {
        frontLeftDrive.setPower(fl);
        backLeftDrive.setPower(bl);
        frontRightDrive.setPower(fr);
        backRightDrive.setPower(br);
    }

    private void stopDrive() {
        setDrivePower(0, 0, 0, 0);
    }

    /** Waits while still allowing the OpMode to be stopped. */
    private void waitMillis(long millis) {
        long end = System.currentTimeMillis() + millis;
        while (opModeIsActive() && System.currentTimeMillis() < end) {
            idle();
        }
    }

    private void setZeroPowerBrake() {
        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
}