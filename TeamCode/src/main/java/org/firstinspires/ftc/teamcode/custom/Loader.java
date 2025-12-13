package org.firstinspires.ftc.teamcode.custom;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.custom.CheeksKicker;
import org.firstinspires.ftc.teamcode.custom.Intake;

public class Loader {
    private com.qualcomm.robotcore.hardware.DistanceSensor tofFront;
    CheeksKicker cheeks;
    Intake intake;
    ElapsedTime time;
    double middleDistance;
    public boolean ballPreviouslyDetected = false;

    public char left = ' ';
    public char middle = ' ';
    public char right = ' ';

    public Loader(HardwareMap hwmap) {
        time = new ElapsedTime();
        tofFront = hwmap.get(com.qualcomm.robotcore.hardware.DistanceSensor.class,"middleDistance");
        cheeks = new CheeksKicker(hwmap, time);
        intake = new Intake(hwmap, time);
    }

    public double getDistance() {
        return tofFront.getDistance(DistanceUnit.MM);
    }

    public boolean intake() {
        intake.intake();
        middleDistance = getDistance();
        boolean ballDetected = middleDistance < 120;

        if (ballDetected) {
            if(left == ' ' && cheeks.leftCheek.getPosition() == 0.0) {
                cheeks.leftUp();
                left = 'F';
                return true;
            } else if(right == ' ' && cheeks.rightCheek.getPosition() == 0.0) {
                cheeks.rightUp();
                right = 'F';
                return true;
            } else if (middle == ' ' && cheeks.leftCheek.getPosition() != 0.0 && cheeks.leftCheek.getPosition() != 0.0) {
                middle = 'F';
                return true;
            }
        }
        return false;
    }
}