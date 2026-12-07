package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "Kaius_TeleOp")
public class Kaius_TeleOp_Code extends LinearOpMode {
    DcMotor frontRight;
    DcMotor frontLeft;
    DcMotor backRight;
    DcMotor backLeft;
    DcMotor Intake;
    DcMotor Outtake;
    CRServo Right_Servo;
    CRServo Left_Servo;
    CRServo Transfer;

    @Override
    public void runOpMode() {
        frontRight = hardwareMap.get(DcMotor.class, "front_right_drive");
        frontLeft = hardwareMap.get(DcMotor.class, "front_left_drive");
        backRight = hardwareMap.get(DcMotor.class, "back_right_drive");
        backLeft = hardwareMap.get(DcMotor.class, "back_left_drive");
        Intake = hardwareMap.get(DcMotor.class, "intake");
        Outtake = hardwareMap.get(DcMotor.class, "outtake");
        Right_Servo = hardwareMap.get(CRServo.class, "servo_one");
        Left_Servo = hardwareMap.get(CRServo.class, "servo_two");
        Transfer = hardwareMap.get(CRServo.class, "servo_three");

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        boolean intakeOn = false;
        boolean outtakeOn = false;

        waitForStart();

        while (opModeIsActive()) {
            // ==========================================
            // DRIVER 1 (gamepad1): Mecanum Drivetrain
            // ==========================================
            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;

            double frontLeftPower = y + x + rx;
            double backLeftPower = y - x + rx;
            double frontRightPower = y - x - rx;
            double backRightPower = y + x - rx;

            double max = Math.max(Math.abs(frontLeftPower), Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower /= max;
                backLeftPower /= max;
                frontRightPower /= max;
                backRightPower /= max;
            }

            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            // ==========================================
            // DRIVER 2 (gamepad2): Mechanisms & Servos
            // ==========================================
            // Intake Control
            if (gamepad2.right_trigger > 0.1) {
                intakeOn = true;
            }
            if (gamepad2.left_trigger > 0.1) {
                intakeOn = false;
            }

            if (intakeOn) {
                Intake.setPower(0.75);
            } else {
                Intake.setPower(0.0);
            }

            // Outtake Control
            if (gamepad2.left_bumper) {
                outtakeOn = true;
            }
            if (gamepad2.right_bumper) {
                outtakeOn = false;
            }

            if (outtakeOn) {
                Outtake.setPower(1.0);
            } else {
                Outtake.setPower(0.0);
            }

            // Right Continuous Rotation Servo
            if (gamepad2.x) {
                Right_Servo.setPower(1.0);
            }
            if (gamepad2.y) {
                Right_Servo.setPower(0.0);
            }

            // Left Continuous Rotation Servo
            if (gamepad2.a) {
                Left_Servo.setPower(1.0);
            }
            if (gamepad2.b) {
                Left_Servo.setPower(0.0);
            }

            // Transfer Continuous Rotation Servo
            if (gamepad2.left_stick_button) {
                Transfer.setPower(1.0);
            }
            if (gamepad2.right_stick_button) {
                Transfer.setPower(0.0);
            }

            // Telemetry Output
            telemetry.addData("Status", "Running");
            telemetry.addData("Drive Power (FL/FR)", "%.2f | %.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Intake State", intakeOn ? "ON" : "OFF");
            telemetry.addData("Outtake State", outtakeOn ? "ON" : "OFF");
            telemetry.update();
        }
    }
}
