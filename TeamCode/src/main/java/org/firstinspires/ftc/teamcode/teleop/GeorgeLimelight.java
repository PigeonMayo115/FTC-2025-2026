package org.firstinspires.ftc.teamcode.teleop;


import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.canvas.Canvas;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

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
        // try printing the robot on the field overlay
        TelemetryPacket packet = new TelemetryPacket();
        fieldOverlay = packet.fieldOverlay();

        fieldOverlay.setStroke("blue");

        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());
        LLResult result = limelight.getLatestResult(); // Get latest information from limelight

        if (result.isValid()) { // If the data is valid
            Pose3D botpose = result.getBotpose();
            Pose3D botpose2 = result.getBotpose_MT2();

            // draw bot on field
            double robotX = botpose.getPosition().x;
            double robotY = botpose.getPosition().y;
            double robotHeading = orientation.getYaw();

            fieldOverlay.strokeCircle(robotX, robotY, 12);
            double arrowX = robotX + Math.cos(robotHeading) * 10;
            double arrowY = robotY + Math.sin(robotHeading) * 10;
            fieldOverlay.strokeLine(robotX, robotY, arrowX, arrowY);

            FtcDashboard.getInstance().sendTelemetryPacket(packet);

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
