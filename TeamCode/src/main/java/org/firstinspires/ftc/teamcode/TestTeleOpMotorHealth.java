package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

@TeleOp(name = "Motor & Servo Health Benchmark")
public class TestTeleOpMotorHealth extends LinearOpMode {
    DcMotorEx fl;
    DcMotorEx fr;
    DcMotorEx bl;
    DcMotorEx br;
    DcMotorEx Intake;
    DcMotorEx Outtake;
    CRServo Transfer;
    CRServo Bob;
    CRServo Tim;
    @Override
    public void runOpMode() {
        // 1. Map all 6 motors
        DcMotorEx fl = hardwareMap.get(DcMotorEx.class, "FL");
        DcMotorEx fr = hardwareMap.get(DcMotorEx.class, "FR");
        DcMotorEx bl = hardwareMap.get(DcMotorEx.class, "BL");
        DcMotorEx br = hardwareMap.get(DcMotorEx.class, "BR");
        DcMotorEx intake = hardwareMap.get(DcMotorEx.class, "Int");
        DcMotorEx outtake = hardwareMap.get(DcMotorEx.class, "Out");

        // 2. Map all 3 CRServos
        CRServo transfer = hardwareMap.get(CRServo.class, "Trn");
        CRServo bob = hardwareMap.get(CRServo.class, "B");
        CRServo tim = hardwareMap.get(CRServo.class, "T");

        DcMotorEx[] driveMotors = {fl, fr, bl, br};
        DcMotorEx[] mechMotors = {intake, outtake};
        DcMotorEx[] allMotors = {fl, fr, bl, br, intake, outtake};
        String[] motorNames = {"FL", "FR", "BL", "BR", "Intake", "Outtake"};

        CRServo[] servos = {transfer, bob, tim};

        VoltageSensor battery = hardwareMap.voltageSensor.iterator().next();

        double[] maxVelocity = new double[allMotors.length];
        double[] peakCurrent = new double[allMotors.length];

        for (DcMotorEx m : allMotors) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        boolean prevB = false;

        waitForStart();

        while (opModeIsActive()) {
            double drivePower = 0.0;
            double mechPower = 0.0;
            double servoPower = 0.0;

            // Global test: [A] All Forward, [X] All Reverse
            if (gamepad1.a) {
                drivePower = 1.0;
                mechPower = 1.0;
                servoPower = 1.0;
            } else if (gamepad1.x) {
                drivePower = -1.0;
                mechPower = -1.0;
                servoPower = -1.0;
            } else {
                // Isolated Drivetrain: [RB] Forward, [RT] Reverse
                if (gamepad1.right_bumper) {
                    drivePower = 1.0;
                } else if (gamepad1.right_trigger > 0.5) {
                    drivePower = -1.0;
                }

                // Isolated Intake/Outtake: [LB] Forward, [LT] Reverse
                if (gamepad1.left_bumper) {
                    mechPower = 1.0;
                } else if (gamepad1.left_trigger > 0.5) {
                    mechPower = -1.0;
                }

                // Isolated CRServos: [Y] Forward (or Reverse if holding D-Pad Down)
                if (gamepad1.y) {
                    servoPower = gamepad1.dpad_down ? -1.0 : 1.0;
                }
            }

            // Apply powers
            for (DcMotorEx m : driveMotors) m.setPower(drivePower);
            for (DcMotorEx m : mechMotors) m.setPower(mechPower);
            for (CRServo s : servos) s.setPower(servoPower);

            // Reset stats once per [B] press
            if (gamepad1.b && !prevB) {
                for (int i = 0; i < allMotors.length; i++) {
                    maxVelocity[i] = 0;
                    peakCurrent[i] = 0;
                    allMotors[i].setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
                    allMotors[i].setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
                }
            }
            prevB = gamepad1.b;

            // Telemetry Header
            telemetry.addData("All", "[A] Fwd | [X] Rev | [B] Reset");
            telemetry.addData("Subsystems", "[RB/RT] Drive | [LB/LT] Mech | [Y] Servos");
            telemetry.addData("Battery / Servos", "%.2f V | Servo Power: %.1f", battery.getVoltage(), servoPower);
            telemetry.addLine("----------------------------------------");

            // Motor Telemetry
            for (int i = 0; i < allMotors.length; i++) {
                double vel = Math.abs(allMotors[i].getVelocity());
                double amps = allMotors[i].getCurrent(CurrentUnit.AMPS);

                if (vel > maxVelocity[i]) maxVelocity[i] = vel;
                if (amps > peakCurrent[i]) peakCurrent[i] = amps;

                telemetry.addData(motorNames[i], "Vel: %.0f (Max %.0f) | Cur: %.2fA (Max %.2fA) | Pos: %d",
                        vel, maxVelocity[i], amps, peakCurrent[i], allMotors[i].getCurrentPosition());
            }

            telemetry.update();
        }
    }
}
