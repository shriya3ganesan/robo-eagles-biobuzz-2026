package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Kaius_practice_Camera_Code")
public class Kaius_practice_Camera_Code extends LinearOpMode {

    private HuskyLens camera;
    // Tracking state variables
    private String currentMode = "COLOR";
    private int targetIdFilter = 0; // 0 = detect all IDs, 1+ = filter specific ID
    private boolean dpadLeftWasPressed = false;
    private boolean dpadRightWasPressed = false;

    @Override
    public void runOpMode() {
        // 1. Hardware Map (must match your Driver Hub configuration name)
        camera = hardwareMap.get(HuskyLens.class, "huskylens");

        // 2. Verify I2C connection & set default algorithm
        if (!camera.knock()) {
            telemetry.addData("Status", "ERROR - Check HuskyLens I2C wiring/protocol!");
        } else {
            telemetry.addData("Status", "Connected & Ready - Press Play");
        }

        camera.selectAlgorithm(HuskyLens.Algorithm.COLOR_RECOGNITION);
        telemetry.addData("Controls", "A: Tag | B: Color | X: Track | D-Pad L/R: Filter ID");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // --- A. LIVE MODE SWITCHING ---
            if (gamepad1.a && !currentMode.equals("TAG")) {
                camera.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION);
                currentMode = "TAG";
            } else if (gamepad1.b && !currentMode.equals("COLOR")) {
                camera.selectAlgorithm(HuskyLens.Algorithm.COLOR_RECOGNITION);
                currentMode = "COLOR";
            } else if (gamepad1.x && !currentMode.equals("TRACK")) {
                camera.selectAlgorithm(HuskyLens.Algorithm.OBJECT_TRACKING);
                currentMode = "TRACK";
            }

            // --- B. LIVE ID FILTERING (D-Pad Left/Right) ---
            if (gamepad1.dpad_right && !dpadRightWasPressed) {
                targetIdFilter++;
            }
            dpadRightWasPressed = gamepad1.dpad_right;

            if (gamepad1.dpad_left && !dpadLeftWasPressed && targetIdFilter > 0) {
                targetIdFilter--;
            }
            dpadLeftWasPressed = gamepad1.dpad_left;

            // --- C. FETCH BLOCKS (All IDs vs Specific ID) ---
            HuskyLens.Block[] blocks;
            if (targetIdFilter == 0) {
                blocks = camera.blocks();
            } else {
                blocks = camera.blocks(targetIdFilter);
            }

            telemetry.addData("Mode", currentMode);
            telemetry.addData("ID Filter", (targetIdFilter == 0) ? "ALL (0)" : "ID " + targetIdFilter);
            telemetry.addData("Objects Detected", blocks.length);

            if (blocks.length > 0) {
                // --- D. FIND THE LARGEST (CLOSEST) TARGET ---
                HuskyLens.Block bestTarget = blocks[0];
                int maxArea = bestTarget.width * bestTarget.height;

                for (HuskyLens.Block b : blocks) {
                    int area = b.width * b.height;
                    if (area > maxArea) {
                        maxArea = area;
                        bestTarget = b;
                    }
                }

                // --- E. CALCULATE STEERING ERROR (-160 to +160) ---
                int xError = bestTarget.x - 160;

                telemetry.addData("Locked ID", bestTarget.id);
                telemetry.addData("Center (X, Y)", bestTarget.x + ", " + bestTarget.y);
                telemetry.addData("Steering Error", xError + " px");
                telemetry.addData("Size (W x H)", bestTarget.width + " x " + bestTarget.height);

                if (bestTarget.x < 135) {
                    telemetry.addData("Alignment", "LEFT (Turn Left)");
                } else if (bestTarget.x > 185) {
                    telemetry.addData("Alignment", "RIGHT (Turn Right)");
                } else {
                    telemetry.addData("Alignment", "CENTERED");
                }
            } else {
                telemetry.addData("Alignment", "NO TARGET");
            }

            telemetry.update();
        }
    }
}
