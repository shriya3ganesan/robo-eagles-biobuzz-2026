package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Motor Health Benchmark")
public class TestTeleOpMotorHealth extends LinearOpMode {

    DcMotor frontLeft;
    DcMotor frontRight;
    DcMotor backLeft;
    DcMotor backRight;
    DcMotor Intake;
    DcMotor Outtake;
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;

    @Override
    public void runOpMode() {
        // Change "testMotor" to match your Robot Configuration name
        DcMotorEx motor = hardwareMap.get(DcMotorEx.class, "testMotor");
        VoltageSensor battery = hardwareMap.voltageSensor.iterator().next();

        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        double maxVelocity = 0;
        double peakCurrent = 0;

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                motor.setPower(1.0);
            } else {
                motor.setPower(0.0);
            }

            if (gamepad1.b) {
                maxVelocity = 0;
                peakCurrent = 0;
                motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            }

            double currentVelocity = Math.abs(motor.getVelocity());
            double currentAmps = motor.getCurrent(CurrentUnit.AMPS);

            if (currentVelocity > maxVelocity) maxVelocity = currentVelocity;
            if (currentAmps > peakCurrent) peakCurrent = currentAmps;

            telemetry.addData("Controls", "Hold [A] to test | Press [B] to reset");
            telemetry.addData("Battery Voltage", "%.2f V", battery.getVoltage());
            telemetry.addData("Live Velocity", "%.1f ticks/sec", currentVelocity);
            telemetry.addData("Peak Velocity", "%.1f ticks/sec", maxVelocity);
            telemetry.addData("Live Current", "%.2f A", currentAmps);
            telemetry.addData("Peak Current", "%.2f A", peakCurrent);
            telemetry.addData("Encoder Position", motor.getCurrentPosition());
            telemetry.update();
        }
    }
}

