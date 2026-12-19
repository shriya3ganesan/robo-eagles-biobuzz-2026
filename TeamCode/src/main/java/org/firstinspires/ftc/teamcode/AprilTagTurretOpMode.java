package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@TeleOp(name = "Comp_TeleOp")
public class AprilTagTurretOpMode extends LinearOpMode {

    // Hardware Mapping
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
    CRServo Turret;

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    private static final double SEARCH_SPEED = 0.4;
    private static final double TRACKING_GAIN = 0.02;
    private static final double BEARING_DEADBAND = 1.5;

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
        Turret = hardwareMap.get(CRServo.class, "turret_servo");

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


        aprilTag = new AprilTagProcessor.Builder()
                .setTagLibrary(AprilTagGameDatabase.getCurrentGameTagLibrary())
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(aprilTag)
                .build();

        boolean intakeOn = false;
        boolean intakeReverse = false;
        boolean outtakeOn = false;
        boolean autoTurretEnabled = true;

        double outtakePower = -0.60;

        DcMotorEx[] allMotors = {frontLeft, frontRight, backLeft, backRight, Intake, Outtake};
        String[] motorNames = {"FL", "FR", "BL", "BR", "Intake", "Outtake"};

        double[] maxVelocity = new double[allMotors.length];
        double[] peakCurrent = new double[allMotors.length];

        VoltageSensor battery = hardwareMap.voltageSensor.iterator().next();

        for (DcMotorEx motor : allMotors) {
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        boolean prevB = false;
        boolean prevDpadLeft = false;
        boolean prevDpadUp = false;
        boolean prevDpadDown = false;
        boolean prevA2 = false;

        telemetry.addData("Status", "Comp TeleOp Ready");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            boolean dpadLeftPressed = gamepad2.dpad_left && !prevDpadLeft;
            boolean dpadUpPressed = gamepad2.dpad_up && !prevDpadUp;
            boolean dpadDownPressed = gamepad2.dpad_down && !prevDpadDown;
            boolean a2Pressed = gamepad2.a && !prevA2;

            prevDpadLeft = gamepad2.dpad_left;
            prevDpadUp = gamepad2.dpad_up;
            prevDpadDown = gamepad2.dpad_down;
            prevA2 = gamepad2.a;

            if (a2Pressed) {
                autoTurretEnabled = !autoTurretEnabled;
            }

            if (gamepad1.b && !prevB) {
                for (int i = 0; i < allMotors.length; i++) {
                    maxVelocity[i] = 0;
                    peakCurrent[i] = 0;
                    allMotors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    allMotors[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                }
            }
            prevB = gamepad1.b;

            // Drive SetUp
            double drive = gamepad1.left_stick_x;
            double strafe = -gamepad1.left_stick_y;
            double turn = gamepad1.right_stick_x;

            double frontLeftPower = drive + strafe + turn;
            double backLeftPower = drive - strafe - turn;
            double frontRightPower = drive - strafe + turn;
            double backRightPower = drive + strafe - turn;

            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
            ));

            frontLeft.setPower(frontLeftPower / max);
            frontRight.setPower(frontRightPower / max);
            backLeft.setPower(backLeftPower / max);
            backRight.setPower(backRightPower / max);

            // Controls for Intake
            if (gamepad2.right_bumper) {
                intakeOn = true;
                intakeReverse = false;
            }
            if (gamepad2.left_bumper) {
                intakeOn = false;
                intakeReverse = false;
            }
            if (dpadLeftPressed) {
                intakeOn = false;
                intakeReverse = true;
            }

            if (intakeOn) {
                Intake.setPower(0.75);
                Bob.setPower(1);
                Tim.setPower(-1);
            } else if (intakeReverse) {
                Intake.setPower(-0.75);
                Bob.setPower(1);
                Tim.setPower(-1);
            } else {
                Intake.setPower(0);
                Bob.setPower(0);
                Tim.setPower(0);
            }

            // Ajustments for Outtake
            if (dpadUpPressed) {
                outtakePower -= 0.02;
            }
            if (dpadDownPressed) {
                outtakePower += 0.02;
            }
            outtakePower = Math.max(-1.0, Math.min(0.0, outtakePower));

            if (gamepad2.right_trigger > 0.1) {
                outtakeOn = true;
            }
            if (gamepad2.left_trigger > 0.1) {
                outtakeOn = false;
            }

            // Logic for AprilTag and Turret
            String turretStatus = "MANUAL OFF";

            if (autoTurretEnabled) {
                List<AprilTagDetection> currentDetections = aprilTag.getDetections();
                AprilTagDetection targetTag = null;

                for (AprilTagDetection detection : currentDetections) {
                    if (detection.ftcPose != null) {
                        targetTag = detection;
                        break;
                    }
                }

                if (targetTag != null) {
                    double bearingError = targetTag.ftcPose.bearing;

                    if (Math.abs(bearingError) > BEARING_DEADBAND) {
                        double turnPower = Range.clip(bearingError * TRACKING_GAIN, -1.0, 1.0);
                        Turret.setPower(turnPower);
                    } else {
                        Turret.setPower(0.0);
                    }

                    Outtake.setPower(outtakePower);

                    if (targetTag instanceof AprilTagSingleDetection) {
                        int tagId = ((AprilTagSingleDetection) targetTag).id;
                        turretStatus = String.format("LOCKED (ID: %d | Err: %.1f)", tagId, bearingError);
                    } else {
                        turretStatus = String.format("LOCKED (Cluster | Err: %.1f)", bearingError);
                    }
                } else {
                    Turret.setPower(SEARCH_SPEED);
                    Outtake.setPower(0);
                    turretStatus = "SEARCHING...";
                }
            } else {
                Turret.setPower(0);
                Outtake.setPower(outtakeOn ? outtakePower : 0);
            }

            // Servos
            Transfer.setPower(gamepad2.x ? -0.45 : 0);
            Flower.setPower(gamepad2.y ? 1 : 0);

            // Telemetry
            telemetry.addData("Auto Turret (G2 A)", autoTurretEnabled ? "ON" : "OFF");
            telemetry.addData("Turret Status", turretStatus);
            telemetry.addData("Intake On", intakeOn);
        }
    }
}