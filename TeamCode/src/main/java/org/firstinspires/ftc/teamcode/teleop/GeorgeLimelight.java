package org.firstinspires.ftc.teamcode.teleop;


import com.bylazar.field.Canvas;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.acmerobotics.dashboard.telemetry;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

package org.firstinspires.ftc.teamcode.field;
import com.bylazar.field.PanelsFieldimport com.bylazar.field.Style

@TeleOp(name = "George Limelight", group = "TeleOp")
public class GeorgeLimelight extends OpMode {
    private Limelight3A limelight;
    private IMU imu;

    Canvas fieldOverlay;

    @Override
    public void init() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight"); // Hardware map
        limelight.pipelineSwitch(0); // Set pipeline to 0
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD, RevHubOrientationOnRobot.UsbFacingDirection.UP);
        imu.initialize(new IMU.Parameters(revHubOrientationOnRobot));

        telemetry.setMsTransmissionInterval(11);
    }

    @Override
    public void start() {
        limelight.start(); // Start polling data from limelight
    }

    @Override
    public void loop() {
        TelemetryPacket packet = new TelemetryPacket();
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());
        LLResult result = limelight.getLatestResult(); // Get latest information from limelight

        if (result.isValid()) { // If the data is valid
            Pose3D botpose = result.getBotpose();
            Pose3D botpose2 = result.getBotpose_MT2();

            telemetry.addData("Target X", result.getTx());
            telemetry.addData("Target Area", result.getTx());
            telemetry.addData("txnc", result.getTxNC());
            telemetry.addData("ty", result.getTy());
            telemetry.addData("tync", result.getTyNC());
            telemetry.addLine();
            telemetry.addData("Botpose MT1", botpose.toString());
            telemetry.addData("Botpose MT2", botpose2.toString());
        } else {
            telemetry.addData("Limelight", "No data available");
        }

        telemetry.update();
    }
}
