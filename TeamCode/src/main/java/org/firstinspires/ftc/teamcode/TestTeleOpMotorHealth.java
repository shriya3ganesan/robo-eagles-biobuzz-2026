package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Motor & Servo Health Benchmark")
public class TestTeleOpMotorHealth extends LinearOpMode {

    DcMotorEx frontLeft, frontRight, backLeft, backRight;
    DcMotorEx intake, outtake;
    CRServo transfer, bob, tim, flower;

    @Override
    public void runOpMode() {
        // 1. Map all 6 motors
        DcMotorEx fl = hardwareMap.get(DcMotorEx.class, "frontLeft");
        DcMotorEx fr = hardwareMap.get(DcMotorEx.class, "frontRight");
        DcMotorEx bl = hardwareMap.get(DcMotorEx.class, "backLeft");
        DcMotorEx br = hardwareMap.get(DcMotorEx.class, "backRight");
        DcMotorEx intake = hardwareMap.get(DcMotorEx.class, "Intake");
        DcMotorEx outtake = hardwareMap.get(DcMotorEx.class, "Outtake");
        // 1. Map all 6 motors directly to class variables
        frontLeft = hardwareMap.get(DcMotorEx.class, "a");
        frontRight = hardwareMap.get(DcMotorEx.class, "b");
        backLeft = hardwareMap.get(DcMotorEx.class, "c");
        backRight = hardwareMap.get(DcMotorEx.class, "d");
        intake = hardwareMap.get(DcMotorEx.class, "int");
        outtake = hardwareMap.get(DcMotorEx.class, "out");

        transfer = hardwareMap.get(CRServo.class, "CR");
        bob = hardwareMap.get(CRServo.class, "S1");
        tim = hardwareMap.get(CRServo.class, "S2");
        flower = hardwareMap.get(CRServo.class, "F");

        // 2. Map all 3 CRServos
        CRServo transfer = hardwareMap.get(CRServo.class, "Transfer");
        CRServo bob = hardwareMap.get(CRServo.class, "Bob");
        CRServo tim = hardwareMap.get(CRServo.class, "Tim");
        // set drietion
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        // configure motors
        DcMotorEx[] allMotors = {frontLeft, frontRight, backLeft, backRight, intake, outtake};
        String[] motorNames = {"FL", "FR", "BL", "BR", "Intake", "Outtake"};

        for (DcMotorEx m : allMotors) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        double[] maxVelocity = new double[allMotors.length];
        double[] peakCurrent = new double[allMotors.length];

        boolean intakeOn = false;
        boolean outtakeOn = false;
        boolean intakeReverse = false;
        double outtakePower = -0.60;

        telemetry.addData("Status", "Jeff 2 TeleOp Ready!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // DRIVE CONTROLS (Fixed forward/strafe axes)
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            double frontLeftPower = drive + strafe + turn;
            double backLeftPower = drive - strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backRightPower = drive + strafe - turn;

            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
            ));

            frontLeft.setPower(frontLeftPower / max);
            frontRight.setPower(frontRightPower / max);
            backLeft.setPower(backLeftPower / max);
            backRight.setPower(backRightPower / max);

            // INTAKE CONTROLS
            if (gamepad2.right_bumper) {
                intakeOn = true;
                intakeReverse = false;
            } else if (gamepad2.left_bumper) {
                intakeOn = false;
                intakeReverse = false;
            } else if (gamepad2.dpadLeftWasPressed()) {
                intakeOn = false;
                intakeReverse = true;
            }

            if (intakeOn) {
                intake.setPower(0.75);
                bob.setPower(1.0);
                tim.setPower(-1.0);
            } else if (intakeReverse) {
                intake.setPower(-0.75);
                bob.setPower(1.0);
                tim.setPower(-1.0);
            } else {
                intake.setPower(0.0);
                bob.setPower(0.0);
                tim.setPower(0.0);
            }

            // OUTTAKE CONTROLS
            if (gamepad2.dpadUpWasPressed()) outtakePower -= 0.02;
            if (gamepad2.dpadDownWasPressed()) outtakePower += 0.02;
            outtakePower = Math.max(-1.0, Math.min(0.0, outtakePower));

            if (gamepad2.right_trigger > 0.1) outtakeOn = true;
            if (gamepad2.left_trigger > 0.1) outtakeOn = false;

            outtake.setPower(outtakeOn ? outtakePower : 0.0);

            // TRANSFER CONTROLS
            transfer.setPower(gamepad2.x ? -0.45 : 0.0);

            // COMBINED TELEMETRY
            telemetry.addData("Outtake Setting", "%.2f (On: %b)", outtakePower, outtakeOn);
            telemetry.addData("Intake State", intakeOn ? "FWD" : (intakeReverse ? "REV" : "OFF"));
            telemetry.addLine("----------------------------------------");

            for (int i = 0; i < allMotors.length; i++) {
                double vel = Math.abs(allMotors[i].getVelocity());
                double amps = allMotors[i].getCurrent(CurrentUnit.AMPS);

                if (vel > maxVelocity[i]) maxVelocity[i] = vel;
                if (amps > peakCurrent[i]) peakCurrent[i] = amps;

                telemetry.addData(motorNames[i], "Vel: %.0f (Max %.0f) | Cur: %.2fA (Max %.2fA)",
                        vel, maxVelocity[i], amps, peakCurrent[i]);
            }

            telemetry.update();
        }
    }
}
