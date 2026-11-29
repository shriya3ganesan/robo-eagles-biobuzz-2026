
//Does not have hardware map for any of the wheels yet this only returns the heading of the robot
package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

@TeleOp(name = "Get Robot Heading")
public class testGyroHeading extends LinearOpMode {

    // Declare the IMU object
    IMU imu;

    @Override
    public void runOpMode() {
        //Hardware map IMU
        imu = hardwareMap.get(IMU.class, "imu");

        // How the control Hub is mounted on the robot
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.LEFT;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD;

        RevHubOrientationOnRobot orientationOnRobot =
                new RevHubOrientationOnRobot(logoDirection, usbDirection);

        // initialize  IMU with mounting orientation
        imu.initialize(new IMU.Parameters(orientationOnRobot));

        waitForStart();

        // reset heading to 0 degrees everytime it starts
        imu.resetYaw();

        while (opModeIsActive()) {
            // get current orientation angles
            YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();

            // 5. Extract the heading (Yaw) in degrees (-180 to +180)
            double heading = orientation.getYaw(AngleUnit.DEGREES);

            // Display it on the Driver Station
            telemetry.addData("Heading (Degrees)", "%.1f", heading);
            telemetry.update();
        }
    }
}
