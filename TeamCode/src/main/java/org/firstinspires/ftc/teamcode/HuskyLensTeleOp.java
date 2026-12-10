package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;

@TeleOp(name = "Mecanum HuskyLens TeleOp")
public class HuskyLensTeleOp extends LinearOpMode {

    // Motors
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;

    // Intake / Outtake
    DcMotor Intake;
    DcMotor Outtake;

    // Transfer and front servos
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;

    //HuskyLens Camera (I2C)
    HuskyLens huskyLens;

    // AprilTag alignment targets & gains
    static final double TARGET_X = 160.0;        // Center X of 320px HuskyLens view
    static final double TARGET_WIDTH = 90.0;     // Desired tag box width in px (distance)
    static final double X_TOLERANCE = 8.0;       // Deadband in px for X
    static final double WIDTH_TOLERANCE = 5.0;   // Deadband in px for width
    static final double KP_STRAFE = 0.0045;
    static final double KP_DRIVE = 0.0080;
    static final double KP_TURN = 0.0015;
    static final double MAX_ALIGN_POWER = 0.45;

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

        // Motor directions (
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);

        // set default
        boolean intakeOn = false;
        boolean outtakeOn = false;
        boolean intakeReverse = false;

        // Brake behavior
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        frontLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frontRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        backRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // HW map HuskyLens
        huskyLens = hardwareMap.get(HuskyLens.class, "huskylens");

        // Verify communication and set to AprilTag (Tag Recognition) mode
        if (!huskyLens.knock()) {
            telemetry.addLine("HuskyLens not communicating");
        } else {
            huskyLens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
            telemetry.addLine("HuskyLens Initialized (Tag Recognition)");
        }

        telemetry.addLine("Drivetrain Initialized");
        telemetry.addLine("Waiting for Start");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Drive Controls
            double drive = -gamepad1.left_stick_y;
            double strafe = -gamepad1.left_stick_x;
            double turn = gamepad1.right_stick_x;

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

            frontLeft.setPower(frontLeftPower);
            backLeft.setPower(backLeftPower);
            frontRight.setPower(frontRightPower);
            backRight.setPower(backRightPower);

            // Gamepad
            if (gamepad2.right_bumper) {
                intakeOn = true;
            }

            if (gamepad2.left_bumper) {
                intakeOn = false;
            }

            if (intakeOn) {
                Intake.setPower(0.75);
            } else {
                Intake.setPower(0.0);
            }

            if (gamepad2.right_trigger > 0.1) {
                outtakeOn = true;
            } else if (gamepad2.left_trigger > 0.1) {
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

            if (gamepad2.y) {
                HuskyLens.Block[] alignBlocks = huskyLens.blocks();
                if (alignBlocks != null && alignBlocks.length > 0) {
                    HuskyLens.Block tag = alignBlocks[0];
                    double errorX = tag.x - TARGET_X;
                    double errorWidth = TARGET_WIDTH - tag.width;

                    double alignStrafe = (Math.abs(errorX) > X_TOLERANCE)
                            ? Range.clip(-errorX * KP_STRAFE, -MAX_ALIGN_POWER, MAX_ALIGN_POWER)
                            : 0.0;
                    double alignDrive = (Math.abs(errorWidth) > WIDTH_TOLERANCE)
                            ? Range.clip(errorWidth * KP_DRIVE, -MAX_ALIGN_POWER, MAX_ALIGN_POWER)
                            : 0.0;
                    double alignTurn = (Math.abs(errorX) > X_TOLERANCE)
                            ? Range.clip(errorX * KP_TURN, -0.25, 0.25)
                            : 0.0;

                    double fl = alignDrive + alignStrafe + alignTurn;
                    double bl = alignDrive - alignStrafe - alignTurn;
                    double fr = alignDrive - alignStrafe + alignTurn;
                    double br = alignDrive + alignStrafe - alignTurn;

                    double alignMax = Math.max(1.0,
                            Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                                    Math.max(Math.abs(bl), Math.abs(br)))
                    );

                    frontLeft.setPower(fl / alignMax);
                    backLeft.setPower(bl / alignMax);
                    frontRight.setPower(fr / alignMax);
                    backRight.setPower(br / alignMax);
                } else {
                    frontLeft.setPower(0.0);
                    backLeft.setPower(0.0);
                    frontRight.setPower(0.0);
                    backRight.setPower(0.0);
                }
            }

            // HuskyLens AprilTag detection
            HuskyLens.Block[] blocks = huskyLens.blocks();
            telemetry.addData("Detected Tags", blocks.length);

            for (HuskyLens.Block block : blocks) {
                telemetry.addData("Tag ID", block.id);
                telemetry.addData("Position (X, Y)", "(%d, %d)", block.x, block.y);
                telemetry.addData("Size (W x H)", "%d x %d", block.width, block.height);
            }

            // wheel and mechanism telemetry
            telemetry.addData("Drive / Strafe / Turn", "%.2f / %.2f / %.2f", drive, strafe, turn);
            telemetry.addData("FL / FR / BL / BR", "%.2f / %.2f / %.2f / %.2f",
                    frontLeftPower, frontRightPower, backLeftPower, backRightPower);
            telemetry.addData("Intake Power", Intake.getPower());
            telemetry.addData("Outtake Power", Outtake.getPower());
            telemetry.addData("Transfer Power", Transfer.getPower());

            telemetry.update();
        }
    }
}
