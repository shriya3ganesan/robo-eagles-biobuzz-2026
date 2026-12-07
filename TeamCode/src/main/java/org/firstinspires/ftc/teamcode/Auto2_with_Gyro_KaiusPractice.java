package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@Autonomous(name = "Auto2_with_Gyro_KaiusPractice", group = "Test")
public class Auto2_with_Gyro_KaiusPractice extends LinearOpMode {

    // Drivetrain motors
    private DcMotor frontLeft;
    private DcMotor frontRight;
    private DcMotor backLeft;
    private DcMotor backRight;

    // Intake and outtake motors
    private DcMotor intake;
    private DcMotor outtake;

    // Continuous rotation servos
    private CRServo continuousServo;
    private CRServo servo1;
    private CRServo servo2;

    // Gyro / IMU sensor
    private IMU imu;

    // Advanced Encoder Tuning Constants
    static final double COUNTS_PER_MOTOR_REV = 537.7; // Ticks for standard GoBILDA 19.2:1
    static final double DRIVE_GEAR_REDUCTION = 1.0;   // 1.0 if wheels are direct-driven without external gears
    static final double WHEEL_DIAMETER_INCHES = 3.77953; // Standard 96mm Mecanum Wheel diameter in inches
    static final double COUNTS_PER_INCH = (COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION) / (WHEEL_DIAMETER_INCHES * Math.PI);

    @Override
    public void runOpMode() {
        // Initialize drivetrain (Strictly retaining your exact hardware configuration mappings)
        frontLeft = hardwareMap.get(DcMotor.class, "FR");
        frontRight = hardwareMap.get(DcMotor.class, "FL");
        backLeft = hardwareMap.get(DcMotor.class, "BR");
        backRight = hardwareMap.get(DcMotor.class, "BL");

        // Initialize intake and outtake
        intake = hardwareMap.get(DcMotor.class, "Int");
        outtake = hardwareMap.get(DcMotor.class, "Out");

        // Initialize continuous rotation servos
        continuousServo = hardwareMap.get(CRServo.class, "Trn");
        servo1 = hardwareMap.get(CRServo.class, "B");
        servo2 = hardwareMap.get(CRServo.class, "T");

        // Initialize IMU (Gyro) - update UP/FORWARD if your Control Hub is mounted differently
        imu = hardwareMap.get(IMU.class, "imu");
        IMU.Parameters imuParams = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        ));
        imu.initialize(imuParams);

        // Drivetrain directions
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.REVERSE);

        // Brake drivetrain immediately on target arrival to kill drift
        frontLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRight.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Reset encoders before match start
        telemetry.addLine("Status: Resetting Encoders...");
        telemetry.update();
        setDrivetrainMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDrivetrainMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addLine("Status: Advanced Autonomous Ready");
        telemetry.update();

        waitForStart();

        // Zero the gyro heading at match start
        imu.resetYaw();

        if (opModeIsActive()) {
            // STEP 1: Shoot via CR Servo and Outtake simultaneous activation
            telemetry.addLine("Executing: Advanced Shoot Sequence");
            telemetry.update();

            outtake.setPower(-0.49);
            sleep(1500);
            continuousServo.setPower(-0.3);
            outtake.setPower(-0.6); // Active continuous loader feed
            sleep(200);
            continuousServo.setPower(0);
            sleep(200);
            continuousServo.setPower(-0.3);
            sleep(200);
            continuousServo.setPower(0);
            sleep(200);
            continuousServo.setPower(-0.3);

            sleep(3500);

            outtake.setPower(0.0); // Disengage shooting modules
            continuousServo.setPower(0.0);

            // Ensure drivetrain is in encoder-assisted velocity mode
            setDrivetrainMode(DcMotor.RunMode.RUN_USING_ENCODER);

            // STEP 2: Move Backwards
            telemetry.addLine("Executing: Move Backwards (235ms)");
            telemetry.update();
            setDrivePowers(-0.5, -0.5, -0.5, -0.5);
            sleep(235);
            sleep(50);

            // STEP 3: Strafe Left
            telemetry.addLine("Executing: Strafe Left (800ms)");
            telemetry.update();
            setDrivePowers(0.5, -0.5, -0.5, 0.5);
            sleep(800);
            sleep(50);

            // STEP 4: Intake & Drive Forward
            intake.setPower(1.0);
            setDrivePowers(0.5, 0.5, 0.5, 0.5);
            sleep(650);

            setDrivePowers(0, 0, 0, 0);
            sleep(2550);

            intake.setPower(0);
            sleep(50);

            // STEP 5: Strafe Right
            setDrivePowers(-0.5, 0.5, 0.5, -0.5);
            sleep(900);
            sleep(50);

            setDrivePowers(0, 0, 0, 0);
            sleep(100);

            // STEP 6: Second Shoot Sequence
            outtake.setPower(-0.49);
            sleep(1500);
            continuousServo.setPower(-0.3);
            sleep(200);
            continuousServo.setPower(0);
            sleep(200);
            continuousServo.setPower(-0.3);
            sleep(200);
            continuousServo.setPower(0);
            sleep(200);
            continuousServo.setPower(-0.3);

            sleep(3500);

            outtake.setPower(0.0);
            continuousServo.setPower(0.0);

            // STEP 7: Final Repositioning
            setDrivePowers(0.5, -0.5, -0.5, 0.5);
            sleep(485);
            sleep(50);

            setDrivePowers(-0.5, -0.5, -0.5, -0.5);
            sleep(1300);

            setDrivePowers(0.5, -0.5, -0.5, 0.5);
            sleep(275);

            // Example of how you can call a gyro turn anywhere in your sequence:
            // turnToAngle(90.0, 0.4);

            // STEP 8: Final Safety Stop
            telemetry.addLine("Status: Autonomous Path Complete");
            telemetry.addData("Final Gyro Heading", "%.2f deg", getHeading());
            telemetry.update();
            setDrivePowers(0.0, 0.0, 0.0, 0.0);
        }
    }

    /**
     * Turns the robot to a target angle (in degrees) using the IMU.
     * Positive targetAngle = counter-clockwise (left), Negative = clockwise (right).
     */
    public void turnToAngle(double targetAngle, double speed) {
        double currentAngle = getHeading();

        while (opModeIsActive() && Math.abs(targetAngle - currentAngle) > 1.5) {
            currentAngle = getHeading();
            double error = targetAngle - currentAngle;

            // Normalize error to stay between -180 and +180 degrees
            while (error > 180) error -= 360;
            while (error < -180) error += 360;

            double turnPower = (error > 0) ? speed : -speed;

            // Left side backward, right side forward for positive (CCW) turn
            setDrivePowers(-turnPower, turnPower, -turnPower, turnPower);

            telemetry.addData("Target Angle", targetAngle);
            telemetry.addData("Current Heading", "%.2f", currentAngle);
            telemetry.update();
        }

        setDrivePowers(0, 0, 0, 0);
    }

    /**
     * Returns the current yaw heading in degrees (-180 to +180).
     */
    private double getHeading() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);
    }

    /**
     * Helper method to set power to all four drivetrain motors cleanly.
     */
    private void setDrivePowers(double fl, double fr, double bl, double br) {
        frontLeft.setPower(fl);
        frontRight.setPower(fr);
        backLeft.setPower(bl);
        backRight.setPower(br);
    }

    /**
     * Helper method to set RunMode across all four drivetrain motors.
     */
    private void setDrivetrainMode(DcMotor.RunMode mode) {
        frontLeft.setMode(mode);
        frontRight.setMode(mode);
        backLeft.setMode(mode);
        backRight.setMode(mode);
    }
}
