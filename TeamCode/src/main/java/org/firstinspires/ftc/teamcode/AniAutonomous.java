package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotor;


@Autonomous(name = "AniAutonomous")
public class AniAutonomous extends LinearOpMode {

    private DcMotor A;
    private DcMotor B;
    private DcMotor Intake;
    private DcMotor Outtake;
    private Servo Transfer;

    private static final double TICKS_PER_MOTOR_REVOLUTION = 537.6;
    private static final double DRIVE_GEAR_RATIO = 1.0;
    private static final double WHEEL_DIAMETER_INCHES = 3.78;
    private static final double TICKS_PER_INCH =
            (TICKS_PER_MOTOR_REVOLUTION * DRIVE_GEAR_RATIO)
                    / (Math.PI * WHEEL_DIAMETER_INCHES);

    public void driveForDistance(double inches, double power, double timeoutms) {

        A.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        B.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        int target = inchesToTicks(inches);

        A.setTargetPosition(target);
        B.setTargetPosition(target);

        A.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        B.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        A.setPower(power);
        B.setPower(power);

        sleep((long) timeoutms);

        A.setPower(0);
        B.setPower(0);

    }
    private double ticksToInches(double ticks) {
        return ticks / TICKS_PER_INCH;
    }

    private int inchesToTicks(double inches) {
        return (int) Math.round(inches * TICKS_PER_INCH);
    }

    public void turn (double leftDrivePower, double rightDrivePower, double timeoutms){
        A.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        B.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        A.setPower(leftDrivePower);
        B.setPower(rightDrivePower);

        sleep((long) timeoutms);

        A.setPower(0);
        B.setPower(0);

    }

    @Override
    public void runOpMode() {

        A = hardwareMap.get(DcMotor.class, "A");
        B = hardwareMap.get(DcMotor.class, "B");
        Intake = hardwareMap.get(DcMotor.class, "Intake");
        Outtake = hardwareMap.get(DcMotor.class, "Outtake");
        Transfer = hardwareMap.get(Servo.class, "Transfer");

        A.setDirection(DcMotorSimple.Direction.REVERSE);
        B.setDirection(DcMotorSimple.Direction.FORWARD);
        Intake.setDirection(DcMotorSimple.Direction.FORWARD);
        Outtake.setDirection(DcMotorSimple.Direction.FORWARD);


        A.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        B.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        A.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        B.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        waitForStart();

        if (opModeIsActive()){

            driveForDistance(-2,1,2000);
            Outtake.setPower(.8);
            sleep(2000);
            Outtake.setPower(0);
            turn(1,.5,2500);
            driveForDistance(2,1,2000);



        }

    }
}
