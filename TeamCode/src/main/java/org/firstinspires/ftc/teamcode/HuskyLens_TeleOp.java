package org.firstinspires.ftc.teamcode;


import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.Range;




@TeleOp(name = "Mecanum HuskyLens TeleOp")
public class HuskyLens_TeleOp extends LinearOpMode {


    //Motors
    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;


    // Intake / Outtake
    DcMotor Intake;
    DcMotor Outtake;


    //transfer and servos
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;


    //HuskyLens Camera I2C
    HuskyLens huskyLens;


    //AprilTag alignment targets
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


        //Motor directions
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);


        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);


        // Set defaults
        boolean intakeOn = false;
        boolean outtakeOn = false;


        //Brake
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


        //Telepetry and set cam to AprilTag Tag Recognition mode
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


            //Read HuskyLens once per loop
            HuskyLens.Block[] blocks = huskyLens.blocks();
            boolean hasTags = (blocks != null && blocks.length > 0);


            //Drive and Auto-Align controls
            double frontLeftPower;
            double backLeftPower;
            double frontRightPower;
            double backRightPower;


            if (gamepad1.y && hasTags) {
                //Auto-align to the first detected AprilTag
                HuskyLens.Block tag = blocks[0];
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


                frontLeftPower = alignDrive + alignStrafe + alignTurn;
                backLeftPower = alignDrive - alignStrafe + alignTurn;
                frontRightPower = alignDrive - alignStrafe - alignTurn;
                backRightPower = alignDrive + alignStrafe - alignTurn;
            } else {
                //Normal Gamepad 1 Joystick Drive (runs when y isn't pressed or no tag is seen)
                double drive = -gamepad1.left_stick_y;
                double strafe = -gamepad1.left_stick_x;
                double turn = gamepad1.right_stick_x;


                frontLeftPower = drive + strafe + turn;
                backLeftPower = drive - strafe + turn;
                frontRightPower = drive - strafe - turn;
                backRightPower = drive + strafe - turn;
            }


            // Normalize and apply motor powers (every loop)
            double max = Math.max(1.0,
                    Math.max(
                            Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower)),
                            Math.max(Math.abs(backLeftPower), Math.abs(backRightPower))
                    )
            );


            frontLeft.setPower(frontLeftPower / max);
            backLeft.setPower(backLeftPower / max);
            frontRight.setPower(frontRightPower / max);
            backRight.setPower(backRightPower / max);


            //gamepad 2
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


            //telemetry
            telemetry.addData("Mode", (gamepad2.y && hasTags) ? "AUTO-ALIGN" : "MANUAL");
            telemetry.addData("Detected Tags", hasTags ? blocks.length : 0);


            if (hasTags) {
                for (HuskyLens.Block block : blocks) {
                    telemetry.addData("Tag ID", block.id);
                    telemetry.addData("Position (X, Y)", "(%d, %d)", block.x, block.y);
                    telemetry.addData("Size (W x H)", "%d x %d", block.width, block.height);
                }
            }


            telemetry.addData("FL / FR / BL / BR", "%.2f / %.2f / %.2f / %.2f",
                    frontLeft.getPower(), frontRight.getPower(), backLeft.getPower(), backRight.getPower());
            telemetry.addData("Intake Power", Intake.getPower());
            telemetry.addData("Outtake Power", Outtake.getPower());
            telemetry.addData("Transfer Power", Transfer.getPower());


            telemetry.update();
        }
    }
}

