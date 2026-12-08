package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Comp_TeleOp")
public class Comp_TeleOp extends LinearOpMode {

    DcMotorEx frontLeft;
    DcMotorEx frontRight;
    DcMotorEx backLeft;
    DcMotorEx backRight;

    DcMotorEx Intake;
    DcMotorEx Outtake;

    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;
    CRServo Flower;

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotorEx.class, "a");
        backLeft = hardwareMap.get(DcMotorEx.class, "b");
        frontRight = hardwareMap.get(DcMotorEx.class, "c");
        backRight = hardwareMap.get(DcMotorEx.class, "d");

        Intake = hardwareMap.get(DcMotorEx.class, "int");
        Outtake = hardwareMap.get(DcMotorEx.class, "out");

        Transfer = hardwareMap.get(CRServo.class, "CR");
        Bob = hardwareMap.get(CRServo.class, "S1");
        Tim = hardwareMap.get(CRServo.class, "S2");
        Flower = hardwareMap.get(CRServo.class, "F");

        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        boolean intakeOn = false;
        boolean intakeReverse = false;
        boolean outtakeOn = false;

        double outtakePower = -0.60;

        // Health Monitoring Setup
        DcMotorEx[] allMotors = {
                frontLeft,
                frontRight,
                backLeft,
                backRight,
                Intake,
                Outtake
        };

        String[] motorNames = {
                "FL",
                "FR",
                "BL",
                "BR",
                "Intake",
                "Outtake"
        };

        double[] maxVelocity = new double[allMotors.length];
        double[] peakCurrent = new double[allMotors.length];

        VoltageSensor battery =
                hardwareMap.voltageSensor.iterator().next();

        for (DcMotorEx motor : allMotors) {
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        boolean prevB = false;
        boolean prevDpadLeft = false;
        boolean prevDpadUp = false;
        boolean prevDpadDown = false;

        telemetry.addData("Status", "Comp TeleOp Ready");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Edge Detection
            boolean dpadLeftPressed =
                    gamepad2.dpad_left && !prevDpadLeft;

            boolean dpadUpPressed =
                    gamepad2.dpad_up && !prevDpadUp;

            boolean dpadDownPressed =
                    gamepad2.dpad_down && !prevDpadDown;

            prevDpadLeft = gamepad2.dpad_left;
            prevDpadUp = gamepad2.dpad_up;
            prevDpadDown = gamepad2.dpad_down;

            // Reset Health Stats
            if (gamepad1.b && !prevB) {

                for (int i = 0; i < allMotors.length; i++) {

                    maxVelocity[i] = 0;
                    peakCurrent[i] = 0;

                    allMotors[i].setMode(
                            DcMotor.RunMode.STOP_AND_RESET_ENCODER);

                    allMotors[i].setMode(
                            DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                }
            }
            prevB = gamepad1.b;

            // Mecanum Drive
            double drive = gamepad1.left_stick_x;
            double strafe = -gamepad1.left_stick_y;
            double turn = gamepad1.right_stick_x;

            double frontLeftPower = drive + strafe + turn;
            double backLeftPower = drive - strafe - turn;
            double frontRightPower = drive - strafe + turn;
            double backRightPower = drive + strafe - turn;

            double max = Math.max(
                    1.0,
                    Math.max(
                            Math.max(
                                    Math.abs(frontLeftPower),
                                    Math.abs(frontRightPower)
                            ),
                            Math.max(
                                    Math.abs(backLeftPower),
                                    Math.abs(backRightPower)
                            )
                    )
            );

            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;

            frontLeft.setPower(frontLeftPower);
            frontRight.setPower(frontRightPower);
            backLeft.setPower(backLeftPower);
            backRight.setPower(backRightPower);

            // Intake Forward
            if (gamepad2.right_bumper) {
                intakeOn = true;
                intakeReverse = false;
            }

            // Intake Stop
            if (gamepad2.left_bumper) {
                intakeOn = false;
                intakeReverse = false;
            }

            // Intake Reverse
            if (dpadLeftPressed) {
                intakeOn = false;
                intakeReverse = true;
            }

            // Intake Motor
            if (intakeOn) {
                Intake.setPower(0.75);
                Bob.setPower(1);
                Tim.setPower(-1);
            }
            else if (intakeReverse) {
                Intake.setPower(-0.75);
                Bob.setPower(1);
                Tim.setPower(-1);
            }
            else {
                Intake.setPower(0);
                Bob.setPower(0);
                Tim.setPower(0);
            }

            // Outtake Speed Adjustment
            if (dpadUpPressed) {
                outtakePower -= 0.02;
            }

            if (dpadDownPressed) {
                outtakePower += 0.02;
            }

            outtakePower =
                    Math.max(-1.0,
                            Math.min(0.0, outtakePower));

            // Outtake Toggle
            if (gamepad2.right_trigger > 0.1) {
                outtakeOn = true;
            }

            if (gamepad2.left_trigger > 0.1) {
                outtakeOn = false;
            }

            if (outtakeOn) {
                Outtake.setPower(outtakePower);
            } else {
                Outtake.setPower(0);
            }

            // Transfer
            if (gamepad2.x) {
                Transfer.setPower(-0.45);
            } else {
                Transfer.setPower(0);
            }

            // Flower Servo
            if (gamepad2.y) {
                Flower.setPower(1);
            } else {
                Flower.setPower(0);
            }

            // Standard Telemetry
            telemetry.addData("Drive", drive);
            telemetry.addData("Strafe", strafe);
            telemetry.addData("Turn", turn);

            telemetry.addData("FL", frontLeftPower);
            telemetry.addData("FR", frontRightPower);
            telemetry.addData("BL", backLeftPower);
            telemetry.addData("BR", backRightPower);

            telemetry.addData("Intake On", intakeOn);
            telemetry.addData("Reverse", intakeReverse);

            telemetry.addData("Outtake Enabled", outtakeOn);
            telemetry.addData("Outtake Setting", outtakePower);

            telemetry.addLine("--------------------------------");
            telemetry.addLine("MOTOR HEALTH");

            telemetry.addData(
                    "Battery",
                    "%.2fV",
                    battery.getVoltage());

            telemetry.addData(
                    "Reset Stats",
                    "Gamepad1 B");

            for (int i = 0; i < allMotors.length; i++) {

                double velocity =
                        Math.abs(
                                allMotors[i].getVelocity());

                double current =
                        allMotors[i].getCurrent(
                                CurrentUnit.AMPS);

                if (velocity > maxVelocity[i]) {
                    maxVelocity[i] = velocity;
                }

                if (current > peakCurrent[i]) {
                    peakCurrent[i] = current;
                }

                telemetry.addData(
                        motorNames[i],
                        "Vel %.0f | Max %.0f | Cur %.2fA | Peak %.2fA | Pos %d",
                        velocity,
                        maxVelocity[i],
                        current,
                        peakCurrent[i],
                        allMotors[i].getCurrentPosition()
                );
            }

            telemetry.update();
        }

        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);

        Intake.setPower(0);
        Outtake.setPower(0);

        Transfer.setPower(0);
        Bob.setPower(0);
        Tim.setPower(0);
        Flower.setPower(0);
    }
}