package org.firstinspires.ftc.teamcode.custom;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import com.bylazar.configurables.annotations.Configurable;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.custom.CheeksKicker;
import org.firstinspires.ftc.teamcode.custom.Intake;

@Configurable
public class Loader {
    private com.qualcomm.robotcore.hardware.DistanceSensor tofFront;
    CheeksKicker cheeks;
    Intake intake;
    ElapsedTime time;
    double middleDistance;
    public static double middleDetect = 120;
    public boolean ballPreviouslyDetected = false;
    boolean servoDone = false;
    public int loaderStep = 1;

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

    public boolean intake(char arm) {
        intake.intake();
        middleDistance = getDistance();
        boolean ballDetected = middleDistance < middleDetect;

        if (ballDetected) {
            if(arm == 'L') {
                switch (loaderStep) {
                    case 1:
                        cheeks.leftCheek.setPosition(cheeks.leftMax/4);
                        loaderStep = 2;
                        break;
                    case 2:
                        servoDone = Wait.wait(0.3, time.seconds());
                        if(servoDone) {
                            servoDone = false;
                            loaderStep = 5;
                        }
                    case 5:
                        cheeks.leftCheek.setPosition(cheeks.leftMax/3);
                        loaderStep = 6;
                        break;
                    case 6:
                        servoDone = Wait.wait(0.2, time.seconds());
                        if(servoDone) {
                            servoDone = false;
                            loaderStep = 10;
                        }
                    case 10:
                        cheeks.leftCheek.setPosition(cheeks.leftMax/2);
                        loaderStep = 11;
                        break;
                    case 11:
                        servoDone = Wait.wait(0.1, time.seconds());
                        if (servoDone) {
                            servoDone = false;
                            loaderStep = 15;
                        }
                    case 15:
                        cheeks.leftUp();
                        loaderStep = 1;
                        left = 'F';
                        return true;
                }
            } else if(arm == 'R') {
                switch (loaderStep) {
                    case 1:
                        cheeks.rightCheek.setPosition(cheeks.rightMax*2);
                        loaderStep = 2;
                        break;
                    case 2:
                        servoDone = Wait.wait(0.3, time.seconds());
                        if(servoDone) {
                            servoDone = false;
                            loaderStep = 5;
                        }
                    case 5:
                        cheeks.rightCheek.setPosition(cheeks.rightMax*3);
                        loaderStep = 6;
                        break;
                    case 6:
                        servoDone = Wait.wait(0.2, time.seconds());
                        if(servoDone) {
                            servoDone = false;
                            loaderStep = 10;
                        }
                    case 10:
                        cheeks.rightCheek.setPosition(cheeks.rightMax*4);
                        loaderStep = 11;
                        break;
                    case 11:
                        servoDone = Wait.wait(0.1, time.seconds());
                        if(servoDone) {
                            servoDone = false;
                            loaderStep = 15;
                        }
                    case 15:
                        cheeks.rightUp();
                        loaderStep = 1;
                        right = 'F';
                        return true;
                }
            } else if (arm == 'M') {
                middleDistance = getDistance();
                if (middleDistance < middleDetect) {
                    middle = 'F';
                    return true;
                }
            }
        }
        return false;
    }
}