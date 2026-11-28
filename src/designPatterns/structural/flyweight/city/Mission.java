package designPatterns.structural.flyweight.city;

final class Mission {
    static final String[] TITLES = {
            "Posilkani yetkaz", "Pitsani issiq holda yetkaz", "Mijozni manzilga olib bor",
            "Hujjatlarni ofisga yetkaz", "Gullarni to'yga yetkaz", "Kalitni egasiga qaytar"
    };

    final String title;
    final double pickupX;
    final double pickupY;
    final double dropX;
    final double dropY;
    final int reward;
    double timeLeft;
    boolean pickedUp;

    Mission(String title, double pickupX, double pickupY, double dropX, double dropY) {
        this.title = title;
        this.pickupX = pickupX;
        this.pickupY = pickupY;
        this.dropX = dropX;
        this.dropY = dropY;
        double distance = Math.hypot(dropX - pickupX, dropY - pickupY);
        this.reward = 100 + (int) (distance * 6);
        this.timeLeft = 25 + distance / 3.5;
    }

    double targetX() {
        return pickedUp ? dropX : pickupX;
    }

    double targetY() {
        return pickedUp ? dropY : pickupY;
    }
}
