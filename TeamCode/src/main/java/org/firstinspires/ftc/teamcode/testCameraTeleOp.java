package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

@TeleOp(name = "Mecanum Camera TeleOp")
public class testCameraTeleOp extends LinearOpMode {

    // motors
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;

    //Intake/Outake
    DcMotor Intake;
    DcMotor Outtake;

    //Transfer and front servos
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;

    // Camera
    WebcamName webcam;
    VisionPortal visionPortal;
    AprilTagProcessor aprilTag;

    @Override
    public void runOpMode() {

        frontLeft = hardwareMap.get(DcMotor.class, "fl");
        frontRight = hardwareMap.get(DcMotor.class, "fr");
        backLeft = hardwareMap.get(DcMotor.class, "bl");
        backRight = hardwareMap.get(DcMotor.class, "br");
        Intake = hardwareMap.get(DcMotor.class, "Int");
        Outtake = hardwareMap.get(DcMotor.class, "Out");
        Transfer = hardwareMap.get(CRServo.class, "Trn");
        Bob = hardwareMap.get(CRServo.class, "B");
        Tim = hardwareMap.get(CRServo.class, "T");

        // Motor directions front is reversed
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        //set default
        boolean intakeOn = false;
        boolean outtakeOn = false;
        boolean intakeReverse = false;

        // Brake
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        //camera
        webcam = hardwareMap.get(
                WebcamName.class,
                "Webcam 1"
        );


        // initialize april tag processor
        aprilTag = new AprilTagProcessor.Builder()
                .build();

        //initialize vision portal
        visionPortal = new VisionPortal.Builder()
                .setCamera(webcam)
                .addProcessor(aprilTag)
                .build();


        telemetry.addLine("Drivetrain Initialized");
        telemetry.addLine("Camera Initialized");
        telemetry.addLine("Waiting for Start...");
        telemetry.update();

        waitForStart();


        while (opModeIsActive()) {

            double drive = -gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

            // Normalize motor powers
            telemetry.addData("RAW Y", gamepad1.left_stick_y);
            telemetry.addData("CALCULATED DRIVE", drive);

            double frontLeftPower = drive + strafe + turn;
            double backLeftPower = drive - strafe + turn;
            double frontRightPower = drive - strafe - turn;
            double backRightPower = drive + strafe - turn;

            double max = Math.max(1.0,
                    Math.max(
                            Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                            Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
                    )
            );

            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;

            // Apply motor powers
            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            //set gamepad
            if (gamepad2.right_bumper) {
                intakeOn = true;
            }

            if (gamepad2.left_bumper) {
                intakeOn = false;
                intakeReverse = false;
            }

            if (gamepad2.dpad_left) {
                intakeReverse = true;
            }

            if (intakeOn) {
                Intake.setPower(0.75);
            } else {
                Intake.setPower(0.0);
            }

            if (intakeReverse) {
                Intake.setPower(-0.75);
            } else {
                Intake.setPower(0.0);
            }

            if (gamepad2.right_trigger > 0.1) {
                outtakeOn = true;
            }

            if (gamepad2.left_trigger > 0.1) {
                outtakeOn = false;
            }

            if (outtakeOn) {
                Outtake.setPower(-0.48);
            } else {
                Outtake.setPower(0.0);
            }

            if (gamepad2.dpad_up) {
                Bob.setPower(1.0);
            } else if (gamepad2.dpad_down) {
                Bob.setPower(0.0);
            }

            if (gamepad2.a) {
                Tim.setPower(1.0);
            } else if (gamepad2.b) {
                Tim.setPower(0.0);
            }

            if (gamepad2.x) {
                Transfer.setPower(-1.0);
            } else if (gamepad2.y) {
                Transfer.setPower(0.0);
            }

            // April tag camera detection

            for (AprilTagDetection detection :
                    aprilTag.getDetections()) {

                // Check if this is a single AprilTag
                if (detection instanceof AprilTagSingleDetection) {

                    AprilTagSingleDetection singleTag =
                            (AprilTagSingleDetection) detection;

                    telemetry.addData("AprilTag ID", singleTag.id);
                }

                // Camera pose telemetry
                if (detection.ftcPose != null) {

                    telemetry.addData(
                            "Distance (inches)",
                            "%.1f",
                            detection.ftcPose.range
                    );

                    telemetry.addData(
                            "Bearing (degrees)",
                            "%.1f",
                            detection.ftcPose.bearing
                    );

                    telemetry.addData(
                            "Elevation (degrees)",
                            "%.1f",
                            detection.ftcPose.elevation
                    );
                }
            }

            telemetry.addData(
                    "Detected Tags",
                    aprilTag.getDetections().size()
            );

            //Controller Telemetry
            telemetry.addData("Left Stick Y", gamepad1.left_stick_y);
            telemetry.addData("Drive", drive);
            telemetry.addData("Strafe", strafe);
            telemetry.addData("Turn", turn);

            telemetry.addData("FL Power", frontLeftPower);
            telemetry.addData("FR Power", frontRightPower);
            telemetry.addData("BL Power", backLeftPower);
            telemetry.addData("BR Power", backRightPower);

            telemetry.addData("Intake On", intakeOn);
            telemetry.addData("Intake Power", Intake.getPower());
            telemetry.addData("Outtake Power", Outtake.getPower());
            telemetry.addData("Transfer Power", Transfer.getPower());
            telemetry.addData("Bob Power", Bob.getPower());
            telemetry.addData("Tim Power", Tim.getPower());
            telemetry.update();
            telemetry.update();
        }

        // close camera
        visionPortal.close();

    }
}