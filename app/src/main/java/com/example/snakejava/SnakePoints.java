package com.example.snakejava;

public class SnakePoints {
    private int positionX;
    private int positionY;

    public SnakePoints(int startPositionX, int startPositionY){
        this.positionX = startPositionX;
        this.positionY = startPositionY;
    }

    public int getPositionX(){
        return positionX;
    }

    public void setPositionX(int positionX) {
        this.positionX = positionX;
    }

    public int getPositionY() {
        return positionY;
    }

    public void setPositionY(int positionY){
        this.positionY = positionY;
    }
}

