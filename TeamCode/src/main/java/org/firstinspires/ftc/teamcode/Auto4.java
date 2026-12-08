package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;


@Autonomous(name = "Auto4", group = "Autonomous")
public class Auto4 extends LinearOpMode {

    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    private DcMotor intake;
    private DcMotor outtake;

    private CRServo continuousServo;
    private CRServo servo1;
    private CRServo servo2;


    private ElapsedTime runtime = new ElapsedTime();

    static final double COUNTS_PER_MOTOR_REV = 537.7;    // GoBILDA 19.2:1 Yellow Jacket
    static final double DRIVE_GEAR_REDUCTION = 1.0;      // 1.0 if direct-driven
    static final double WHEEL_DIAMETER_INCHES = 3.77953; // 96mm Mecanum Wheel
    static final double COUNTS_PER_INCH = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_INCHES * Math.PI);

    @Override
    public void runOpMode() {

        // FIXED: Matched port mapping ("a", "b", "c", "d") to match Comp_TeleOp
        frontLeft = hardwareMap.get(DcMotor.class, "a");
        frontRight = hardwareMap.get(DcMotor.class, "b");
        backLeft = hardwareMap.get(DcMotor.class, "c");
        backRight = hardwareMap.get(DcMotor.class, "d");

        intake = hardwareMap.get(DcMotor.class, "int");
        outtake = hardwareMap.get(DcMotor.class, "out");

        continuousServo = hardwareMap.get(CRServo.class, "CR");
        servo1 = hardwareMap.get(CRServo.class, "S1");
        servo2 = hardwareMap.get(CRServo.class, "S2");





        // FIXED: Symmetric motor directions matching TeleOp
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addLine("Status: Resetting Encoders...");
        telemetry.update();
        setDrivetrainMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDrivetrainMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addLine("Status: Advanced Autonomous Ready");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            telemetry.addLine("Executing: Advanced Shoot Sequence");
            telemetry.update();

            outtake.setPower(-0.59);
            sleep(3500);
            continuousServo.setPower(-0.45);
            sleep(3000);

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            setDrivetrainMode(DcMotor.RunMode.RUN_USING_ENCODER);

            // NOTE: With standard directions, positive power moves FORWARD and negative moves BACKWARD.
            // If this moves forward instead of backward, flip these four signs to -0.75.
            telemetry.addLine("Executing: Move Backwards");
            telemetry.update();
            setDrivePower(0.5, 0.5, 0.5, 0.5);
            sleep(285);

            stopDrive();
            sleep(100);

            // FIXED: Proper mecanum wheel signs for Strafing Left (FL-, BL+, FR+, BR-)
            telemetry.addLine("Executing: Strafe Left");
            telemetry.update();
            setDrivePower(-0.5, 0.5, 0.5, -0.5);
            sleep(1075);

            stopDrive();
            sleep(100);

            // Intake & drive
            intake.setPower(1.0);
            servo1.setPower(1.0);
            servo2.setPower(-1.0);

            setDrivePower(-0.5, -0.5, -0.5, -0.5);
            sleep(1400);

            stopDrive();
            sleep(800);

            setDrivePower(0.5, 0.5, 0.5, 0.5);
            sleep(100);

            stopDrive();
            sleep(50);

            // Strafe Right (FL+, BL-, FR-, BR+)
            setDrivePower(0.5, -0.5, -0.5, 0.5);
            sleep(1000);

            stopDrive();
            sleep(50);

            setDrivePower(-0.5, -0.5, -0.5, -0.5);
            sleep(250);


            stopDrive();
            sleep(50);

            outtake.setPower(-0.59);
            sleep(3500);
            continuousServo.setPower(-0.45);
            //  outtake.setPower((-0.75));
            sleep(3000);

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            setDrivePower(0.5, 0.5, 0.5, 0.5);
            sleep(250);

            stopDrive();
            sleep(50);

            setDrivePower(-0.5, 0.5, 0.5, -0.5);
            sleep(700);

            stopDrive();
            sleep(50);

            setDrivePower(0.5, 0.5, 0.5, 0.5);
            sleep(1400);
            // sleep(1250);

            stopDrive();
            sleep(50);


            setDrivePower(-0.5, 0.5, 0.5, -0.5);
            sleep(325);

          /*  intake.setPower(0.0);
            servo1.setPower(0.0);
            servo2.setPower(0.0);
            sleep(100);

            stopDrive();
            sleep(50);

       //     setDrivePower(0.75,-0.75 , 0.75, -0.75);
      /      sleep(700);

            stopDrive();
            sleep(50);

            setDrivePower(-0.75, -0.75, -0.75, -0.75);
            sleep(600);

            stopDrive();
            sleep(50);

            outtake.setPower(-0.53);
            sleep(1700);
            continuousServo.setPower(-0.5);
            sleep(3200);

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            setDrivePower(0.75, 0.75, 0.75, 0.75);
            sleep(300);

            stopDrive();
            sleep(50);

            intake.setPower(1.0);
            servo1.setPower(1.0);
            servo2.setPower(-1.0);


            //   setDrivePower(0.75, -0.75, -0.75, 0.75);
            //   sleep(200);

            //  stopDrive();
            //   sleep(50);

            //   setDrivePower(-0.75, -0.75, -0.75, -0.75);
            // sleep(535);

            // stopDrive();
            //sleep(4000);

            // setDrivePower(0.75, 0.75, 0.75, 0.75);
            //  sleep(350);
//
            //   stopDrive();
            //    sleep(50);

          /*  intake.setPower(0);
            servo1.setPower(0);
            servo2.setPower(0);

            setDrivePower(-0.75, 0.75, 0.75, -0.75);
            sleep(340);

            stopDrive();
            sleep(50);

            setDrivePower(-0.75, -0.75, -0.75, -0.75);
            sleep(600);

            stopDrive();
            sleep(250);

            outtake.setPower(-0.535);
            sleep(1700);
            continuousServo.setPower(-0.40);
            sleep(3000);

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            setDrivePower(0.75, 0.75, 0.75, 0.75);
            sleep(275);

            stopDrive();
            sleep(50);

            setDrivePower(0.75, -0.75, -0.75, 0.75);
            sleep(900);

            stopDrive();
            sleep(50);

            // Final positioning maneuvers
            setDrivePower(0.75, 0.75, 0.75, 0.75);
            sleep(290);


            intake.setPower(1.0);
            servo1.setPower(1.0);
            servo2.setPower(-1.0);


           stopDrive();
            sleep(50);

            setDrivePower(-0.75, 0.75, 0.75, -0.75);
            sleep(645);

            stopDrive();
            sleep(50);

            setDrivePower(0.75, 0.75, 0.75, 0.75);
            sleep(175);

            stopDrive();
            sleep(50);

            // Turn right (Left side +, Right side -)
            setDrivePower(0.75, 0.75, -0.75, -0.75);
            sleep(700);

            stopDrive();
            sleep(50);

            setDrivePower(-0.75, -0.75, -0.75, -0.75);
            sleep(450);

            stopDrive();
            sleep(50);
            // Strafe right
            setDrivePower(0.75, 0.75, 0.75, 0.75);
            sleep(295);

            stopDrive();
            sleep(50);

            setDrivePower(0.75, 0.75, -0.75, -0.75);
            sleep(1050);

            stopDrive();
            sleep(50);

            setDrivePower(-0.75, -0.75, -0.75, -0.75);
            sleep(900);

            stopDrive();
            sleep(50);

            setDrivePower(-0.75, 0.75, 0.75, -0.75);
            sleep(950);

            stopDrive();
            sleep(100);

            setDrivePower(-0.75, -0.75, -0.75, -0.75);
            sleep(950);

            stopDrive();
            sleep(100);

            outtake.setPower(-0.55);
            sleep(1150);
            continuousServo.setPower(-0.5);
            sleep(3600);*/

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            // Final Safety Stop
            telemetry.addLine("Status: Autonomous Path Complete");
            telemetry.update();
            stopDrive();

            // TELEMETRY

            // Drivetrain
            telemetry.addData("FL Power", frontLeft.getPower());
            telemetry.addData("FR Power", frontRight.getPower());
            telemetry.addData("BL Power", backLeft.getPower());
            telemetry.addData("BR Power", backRight.getPower());

            // Encoder Positions
            telemetry.addData("FL Encoder", frontLeft.getCurrentPosition());
            telemetry.addData("FR Encoder", frontRight.getCurrentPosition());
            telemetry.addData("BL Encoder", backLeft.getCurrentPosition());
            telemetry.addData("BR Encoder", backRight.getCurrentPosition());

            // Intake
            telemetry.addData("Intake On", intake.getPower() != 0);
            telemetry.addData("Intake Power", intake.getPower());

            // Outtake
            telemetry.addData("Outtake Power", outtake.getPower());

            // Servos
            telemetry.addData("Transfer Power", continuousServo.getPower());
            telemetry.addData("Bob Power", servo1.getPower());
            telemetry.addData("Tim Power", servo2.getPower());

            telemetry.update();
        }
    }

    private void setDrivePower(double fl, double bl, double fr, double br) {
        frontLeft.setPower(fl);
        backLeft.setPower(bl);
        frontRight.setPower(fr);
        backRight.setPower(br);
    }

    private void stopDrive() {
        setDrivePower(0.0, 0.0, 0.0, 0.0);
    }


    private void setDrivetrainMode(DcMotor.RunMode mode) {
        frontLeft.setMode(mode);
        frontRight.setMode(mode);
        backLeft.setMode(mode);
        backRight.setMode(mode);
    }

    // FIXED: Completed the cut-off encoderDrive helper method
    public void encoderDrive(double speed, double leftFrontInches, double rightFrontInches,
                             double leftBackInches, double rightBackInches, double timeoutS) {
        int newLeftFrontTarget;
        int newRightFrontTarget;
        int newLeftBackTarget;
        int newRightBackTarget;

        if (opModeIsActive()) {
            newLeftFrontTarget = frontLeft.getCurrentPosition() + (int) (leftFrontInches * COUNTS_PER_INCH);
            newRightFrontTarget = frontRight.getCurrentPosition() + (int) (rightFrontInches * COUNTS_PER_INCH);
            newLeftBackTarget = backLeft.getCurrentPosition() + (int) (leftBackInches * COUNTS_PER_INCH);
            newRightBackTarget = backRight.getCurrentPosition() + (int) (rightBackInches * COUNTS_PER_INCH);

            frontLeft.setTargetPosition(newLeftFrontTarget);
            frontRight.setTargetPosition(newRightFrontTarget);
            backLeft.setTargetPosition(newLeftBackTarget);
            backRight.setTargetPosition(newRightBackTarget);

            setDrivetrainMode(DcMotor.RunMode.RUN_TO_POSITION);

            runtime.reset();
            setDrivePower(Math.abs(speed), Math.abs(speed), Math.abs(speed), Math.abs(speed));

            while (opModeIsActive() &&
                    (runtime.seconds() < timeoutS) &&
                    (frontLeft.isBusy() && frontRight.isBusy() && backLeft.isBusy() && backRight.isBusy())) {
                telemetry.addData("Target", "Running to %7d :%7d", newLeftFrontTarget, newRightFrontTarget);
                telemetry.addData("Current", "Running at %7d :%7d", frontLeft.getCurrentPosition(), frontRight.getCurrentPosition());
                telemetry.update();
            }

            stopDrive();
            setDrivetrainMode(DcMotor.RunMode.RUN_USING_ENCODER);

        }
    }
}