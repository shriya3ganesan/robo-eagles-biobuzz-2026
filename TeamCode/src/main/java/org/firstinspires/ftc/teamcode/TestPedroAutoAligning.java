package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@TeleOp(name = "TeleOp: AprilTag Shooting Auto-Align", group = "Autonomous")
public class TestPedroAutoAligning extends LinearOpMode {

    // 1. TARGET SHOOTING POSITION (Tune these on your field!)
    private static final int TARGET_TAG_ID = 20;         // Replace with your goal's AprilTag ID
    private static final double DESIRED_DISTANCE_IN = 24.0; // Ideal shooting distance (inches)
    private static final double DESIRED_BEARING_DEG = 0.0;  // 0.0 = tag dead-center in camera
    private static final double DESIRED_YAW_DEG = 0.0;      // 0.0 = robot square to the tag

    // 2. PID / PROPORTIONAL GAINS (Start small and increase until snappy without oscillation)
    private static final double KP_DRIVE = 0.035;  // Forward/backward speed per inch of error
    private static final double KP_STRAFE = 0.04;  // Left/right strafe speed per degree of bearing
    private static final double KP_TURN = 0.025;   // Rotation speed per degree of yaw error
    private static final double MAX_AUTO_POWER = 0.55; // Speed cap during auto-align for safety

    // Hardware & Vision Objects
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() {
        initHardware();
        initVision();

        telemetry.addData("Status", "Initialized. Ready for TeleOp.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Default driver controls (Mecanum)
            double drive = -gamepad1.left_stick_y;
            double strafe = gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            // Check if driver is holding the Auto-Align button (Right Bumper)
            if (gamepad1.right_bumper) {
                AprilTagDetection targetTag = getTargetDetection(TARGET_TAG_ID);

                if (targetTag != null && targetTag.ftcPose != null) {
                    // Calculate errors between current position and ideal shooting spot
                    double rangeError = targetTag.ftcPose.range - DESIRED_DISTANCE_IN;
                    double bearingError = targetTag.ftcPose.bearing - DESIRED_BEARING_DEG;
                    double yawError = targetTag.ftcPose.yaw - DESIRED_YAW_DEG;

                    // Convert errors into motor powers using Proportional control
                    drive = Range.clip(rangeError * KP_DRIVE, -MAX_AUTO_POWER, MAX_AUTO_POWER);
                    strafe = Range.clip(-bearingError * KP_STRAFE, -MAX_AUTO_POWER, MAX_AUTO_POWER);
                    turn = Range.clip(-yawError * KP_TURN, -MAX_AUTO_POWER, MAX_AUTO_POWER);

                    telemetry.addData("Auto-Align", "LOCKED ON TAG " + TARGET_TAG_ID);
                    telemetry.addData("Range (in)", "%.1f (Err: %.1f)", targetTag.ftcPose.range, rangeError);
                    telemetry.addData("Bearing (deg)", "%.1f", targetTag.ftcPose.bearing);
                } else {
                    telemetry.addData("Auto-Align", "SEARCHING... Tag not visible!");
                }
            } else {
                telemetry.addData("Mode", "Manual Drive (Hold RB to Auto-Align)");
            }

            // Apply Mecanum kinematics
            setMecanumPower(drive, strafe, turn);
            telemetry.update();
        }

        visionPortal.close();
    }

    private AprilTagDetection getTargetDetection(int tagId) {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        for (AprilTagDetection detection : detections) {
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection singleDet = (AprilTagSingleDetection) detection;
                if (singleDet.id == tagId) {
                    return singleDet;
                }
            }
        }
        return null;
    }

    private void setMecanumPower(double drive, double strafe, double turn) {
        double denominator = Math.max(Math.abs(drive) + Math.abs(strafe) + Math.abs(turn), 1.0);
        frontLeft.setPower((drive + strafe + turn) / denominator);
        backLeft.setPower((drive - strafe + turn) / denominator);
        frontRight.setPower((drive - strafe - turn) / denominator);
        backRight.setPower((drive + strafe - turn) / denominator);
    }

    private void initHardware() {
        frontLeft = hardwareMap.get(DcMotor.class, "frontLeft");
        frontRight = hardwareMap.get(DcMotor.class, "frontRight");
        backLeft = hardwareMap.get(DcMotor.class, "backLeft");
        backRight = hardwareMap.get(DcMotor.class, "backRight");

        // Standard goBILDA Strafer reversal (left side reversed)
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    private void initVision() {
        aprilTag = new AprilTagProcessor.Builder()
                .setDrawTagID(true)
                .setDrawTagOutline(true)
                .setDrawAxes(true)
                .build();

        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"))
                .addProcessor(aprilTag)
                .build();
    }
}
