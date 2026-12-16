package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;


@TeleOp(name = "Mecanum HuskyLens TeleOp")
public class HuskyLens_TeleOp extends LinearOpMode {

    // Motors
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;

    // Intake / Outtake
    DcMotor Intake;
    DcMotor Outtake;

    // Transfer and servos
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;

    // HuskyLens Camera I2C
    HuskyLens huskyLens;


    // =========================================================
    // ALLIANCE APRILTAG ID CONFIGURATION
    // Update these numbers to match your HuskyLens learned IDs
    // =========================================================
    static final int[] BLUE_TAG_IDS = {1, 2, 3};
    static final int[] RED_TAG_IDS = {4, 5, 6};

    boolean isBlueAlliance = true; // Default to Blue; press Gamepad 1 'X' to toggle
    boolean lastXButton = false;

    // AprilTag alignment targets
    static final double TARGET_X = 160.0;        // Center X of 320px HuskyLens view
    static final double TARGET_WIDTH = 90.0;     // Desired tag box width in px (distance)
    static final double X_TOLERANCE = 8.0;       // Deadband in px for X
    static final double WIDTH_TOLERANCE = 5.0; // Deadband in px for width

    static final double KP_STRAFE = 0.0045;
    static final double KP_DRIVE = 0.0080;
    static final double KP_TURN = 0.0015;
    static final double MAX_ALIGN_POWER = 0.45;

    // Tag persistence settings
    static final double TAG_HOLD_SECONDS = 3.0;  // How long to remember a tag after losing sight
    HuskyLens.Block savedTag = null;
    int lockedTagId = -1;
    ElapsedTime tagTimer = new ElapsedTime();

    private void checkAllianceToggle() {
        boolean xPressed = gamepad1.x;
        if (xPressed && !lastXButton) {
            isBlueAlliance = !isBlueAlliance;
            savedTag = null;
            lockedTagId = -1;
        }
        lastXButton = xPressed;
    }

    private boolean isTargetAllianceTag(int id) {
        int[] targetIds = isBlueAlliance ? BLUE_TAG_IDS : RED_TAG_IDS;
        for (int targetId : targetIds) {
            if (id == targetId) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void runOpMode() {
        frontLeft = hardwareMap.get(DcMotor.class, "a");
        frontRight = hardwareMap.get(DcMotor.class, "b");
        backLeft = hardwareMap.get(DcMotor.class, "c");
        backRight = hardwareMap.get(DcMotor.class, "d");

        Intake = hardwareMap.get(DcMotor.class, "int");
        Outtake = hardwareMap.get(DcMotor.class, "out");

        Transfer = hardwareMap.get(CRServo.class, "CR");
        Bob = hardwareMap.get(CRServo.class, "S1");
        Tim = hardwareMap.get(CRServo.class, "S2");

        // Motor directions
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        // Set defaults
        boolean intakeOn = false;
        boolean outtakeOn = false;

        // Brake
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);


        // HW map
        huskyLens = hardwareMap.get(HuskyLens.class, "HL");
        boolean huskyConnected = huskyLens.knock();
        if (huskyConnected) {
            huskyLens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
        }

        // Allow driver to select Blue or Red alliance BEFORE pressing Play
        while (!isStarted() && !isStopRequested()) {
            checkAllianceToggle();
            telemetry.addLine(huskyConnected ? "HuskyLens Initialized (Tag Recognition)" : "HuskyLens not communicating");
            telemetry.addData("SELECTED ALLIANCE", isBlueAlliance ? "BLUE (Press GP1 X to switch)" : "RED (Press GP1 X to switch)");
            telemetry.addLine("Waiting for Start...");
            telemetry.update();
        }

        waitForStart();

        while (opModeIsActive()) {
            // Allow switching alliance during match if needed
            checkAllianceToggle();

            // Read HuskyLens once per loop
            HuskyLens.Block[] blocks = huskyConnected ? huskyLens.blocks() : null;
            if (blocks != null && blocks.length > 0) {
                HuskyLens.Block bestMatch = null;

                // 1. If already locked onto a specific tag ID while holding Y, look for that exact tag
                if (gamepad1.y && lockedTagId != -1) {
                    for (HuskyLens.Block b : blocks) {
                        if (b.id == lockedTagId && isTargetAllianceTag(b.id)) {
                            bestMatch = b;
                            break;
                        }
                    }
                }

                // 2. Otherwise, grab the first tag that matches our selected Alliance (Blue or Red)
                if (bestMatch == null && !gamepad1.y) {
                    for (HuskyLens.Block b : blocks) {
                        if (isTargetAllianceTag(b.id)) {
                            bestMatch = b;
                            break;
                        }
                    }
                }

                // Update saved tag and reset memory timer if a match was found
                if (bestMatch != null) {
                    savedTag = bestMatch;
                    tagTimer.reset();
                }
            }

            // Expire saved tag if out of sight longer than TAG_HOLD_SECONDS
            if (savedTag != null && tagTimer.seconds() > TAG_HOLD_SECONDS) {
                savedTag = null;
                lockedTagId = -1;
            }

            // Lock onto the current saved tag ID as soon as the driver presses Y
            if (gamepad1.y) {
                if (lockedTagId == -1 && savedTag != null) {
                    lockedTagId = savedTag.id;
                }
            } else {
                lockedTagId = -1;
            }

            boolean hasValidTag = (savedTag != null);

            // Drive and Auto-Align controls
            double frontLeftPower;
            double backLeftPower;
            double frontRightPower;
            double backRightPower;

            if (gamepad1.y && hasValidTag) {
                // Auto-align using the live or remembered AprilTag
                double errorX = savedTag.x - TARGET_X;
                double errorWidth = TARGET_WIDTH - savedTag.width;

                double alignStrafe = (Math.abs(errorX) > X_TOLERANCE)
                        ? Range.clip(-errorX * KP_STRAFE, -MAX_ALIGN_POWER, MAX_ALIGN_POWER) : 0.0;
                double alignDrive = (Math.abs(errorWidth) > WIDTH_TOLERANCE)
                        ? Range.clip(errorWidth * KP_DRIVE, -MAX_ALIGN_POWER, MAX_ALIGN_POWER) : 0.0;
                double alignTurn = (Math.abs(errorX) > X_TOLERANCE)
                        ? Range.clip(errorX * KP_TURN, -0.25, 0.25) : 0.0;

                frontLeftPower = alignDrive + alignStrafe + alignTurn;
                backLeftPower = alignDrive - alignStrafe + alignTurn;
                frontRightPower = alignDrive - alignStrafe - alignTurn;
                backRightPower = alignDrive + alignStrafe - alignTurn;
            } else {
                // Normal Gamepad 1 Joystick Drive
                double drive = -gamepad1.left_stick_y;
                double strafe = -gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;

                frontLeftPower = drive + strafe + turn;
                backLeftPower = drive - strafe + turn;
                frontRightPower = drive - strafe - turn;
                backRightPower = drive + strafe - turn;
            }

            // Normalize and apply motor powers (every loop)
            double max = Math.max(1.0, Math.max(
                    Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                    Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
            ));

            frontLeft.setPower(frontLeftPower / max);
            backLeft.setPower(backLeftPower / max);
            frontRight.setPower(frontRightPower / max);
            backRight.setPower(backRightPower / max);

            // Gamepad 2 Controls
            if (gamepad2.right_bumper) {
                intakeOn = true;
            }
            if (gamepad2.left_bumper) {
                intakeOn = false;
            }
            Intake.setPower(intakeOn ? 0.75 : 0.0);

            if (gamepad2.right_trigger > 0.1) {
                outtakeOn = true;
            } else if (gamepad2.left_trigger > 0.1) {
                outtakeOn = false;
            }
            Outtake.setPower(outtakeOn ? -0.48 : 0.0);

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

            // Telemetry
            telemetry.addData("Alliance", isBlueAlliance ? "BLUE (GP1 X to switch)" : "RED (GP1 X to switch)");
            telemetry.addData("HuskyLens", huskyConnected ? "Connected" : "Not communicating");
            telemetry.addData("Target tag", savedTag == null ? "None" : savedTag.id);
            telemetry.addData("Target age", savedTag == null ? "--" : String.format(java.util.Locale.ROOT, "%.1f s", tagTimer.seconds()));
            telemetry.update();
        }

        // Stop all powered mechanisms when the OpMode ends.
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
        Intake.setPower(0);
        Outtake.setPower(0);
        Transfer.setPower(0);
        Bob.setPower(0);
        Tim.setPower(0);
    }
}

