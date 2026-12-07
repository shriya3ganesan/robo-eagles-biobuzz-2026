package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Autonomous(name = "Kaius Auto Code")
public class Kaius_Auto_Code extends LinearOpMode {
    DcMotor frontRight;
    DcMotor frontLeft;
    DcMotor backRight;
    DcMotor backLeft;
    DcMotor Intake;
    DcMotor Outtake;
    CRServo Right_Servo;
    CRServo Left_Servo;
    CRServo Transfer;

    static final double TICKS_PER_MOTOR_REV = 537.7;
    static final double DRIVE_GEAR_REDUCTION = 1.0;
    static final double WHEEL_DIAMETER_INCHES = 3.77953; // 96mm wheel
    static final double COUNTS_PER_INCH = (TICKS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_INCHES * Math.PI);

    @Override
    public void runOpMode() {
        frontRight = hardwareMap.get(DcMotor.class, "fR");
        frontLeft = hardwareMap.get(DcMotor.class, "fL");
        backRight = hardwareMap.get(DcMotor.class, "bR");
        backLeft = hardwareMap.get(DcMotor.class, "bL");
        Intake = hardwareMap.get(DcMotor.class, "in");
        Outtake = hardwareMap.get(DcMotor.class, "out");
        Right_Servo = hardwareMap.get(CRServo.class, "one");
        Left_Servo = hardwareMap.get(CRServo.class, "two");
        Transfer = hardwareMap.get(CRServo.class, "three");

        // Set motor directions
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        // Set BRAKE behavior so the robot stops precisely at destinations
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Reset encoders
        resetDriveEncoders();

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();

        // Step 1: Drive backward 12 inches
        driveInches(-12, 0.5);

        // Step 2: Drop the outtake mechanism
        Outtake.setPower(1.0);
        sleep(1500);
        Outtake.setPower(0.0);

        // Step 3: Drive backward another 12 inches
        driveInches(-12, 0.5);
    }

    public void driveInches(double inches, double power) {
        if (opModeIsActive()) {
            int newFLTarget = frontLeft.getCurrentPosition() + (int)(inches * COUNTS_PER_INCH);
            int newFRTarget = frontRight.getCurrentPosition() + (int)(inches * COUNTS_PER_INCH);
            int newBLTarget = backLeft.getCurrentPosition() + (int)(inches * COUNTS_PER_INCH);
            int newBRTarget = backRight.getCurrentPosition() + (int)(inches * COUNTS_PER_INCH);

            frontLeft.setTargetPosition(newFLTarget);
            frontRight.setTargetPosition(newFRTarget);
            backLeft.setTargetPosition(newBLTarget);
            backRight.setTargetPosition(newBRTarget);

            frontLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            frontRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backLeft.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            backRight.setMode(DcMotor.RunMode.RUN_TO_POSITION);

            frontLeft.setPower(Math.abs(power));
            frontRight.setPower(Math.abs(power));
            backLeft.setPower(Math.abs(power));
            backRight.setPower(Math.abs(power));

            // CHANGED: Loop runs while ALL motors are still working toward their goals
            while (opModeIsActive() && (frontLeft.isBusy() && frontRight.isBusy() && backLeft.isBusy() && backRight.isBusy())){
                telemetry.addData("Path", "Driving to target: " + inches + " inches");
                telemetry.addData("Current FL", frontLeft.getCurrentPosition());
                telemetry.addData("Target FL", newFLTarget);
                telemetry.update();
            }

            frontLeft.setPower(0);
            frontRight.setPower(0);
            backLeft.setPower(0);
            backRight.setPower(0);

            frontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            frontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            backRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
    }

    public void resetDriveEncoders() {
        frontLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frontRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backLeft.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        backRight.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
    }
}
