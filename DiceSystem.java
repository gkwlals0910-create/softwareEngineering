import java.util.Random;

// 주사위 계산 전담. 입력과 출력은 프론트엔드에서 처리한다.
public final class DiceSystem {
    private static final Random RANDOM = new Random();

    private DiceSystem() {
    }

    // sides면 주사위 1개를 굴려 1부터 sides까지의 값을 반환한다.
    public static int roll(int sides) {
        if (sides <= 0) {
            throw new IllegalArgumentException("sides must be positive");
        }
        return RANDOM.nextInt(sides) + 1;
    }

    public static int rollD20() {
        return roll(20);
    }

    // 초기 스탯 결정 규칙: 6면 주사위 3개의 합(3~18).
    public static int rollStat() {
        return roll(6) + roll(6) + roll(6);
    }

    // 배열 순서는 STR, DEX, INT, LUK이다.
    public static int[] rollInitialStats() {
        return new int[] {rollStat(), rollStat(), rollStat(), rollStat()};
    }

    // 행동 및 명중 판정에 사용하는 보정치: (스탯 - 10) / 2를 내림한다.
    public static int getModifier(int stat) {
        return Math.floorDiv(stat - 10, 2);
    }

    // 이미 굴린 주사위를 인자로 받아 화면의 주사위 값과 판정 결과를 일치시킨다.
    public static int getCheckTotal(int diceValue, int modifier) {
        if (diceValue < 1 || diceValue > 20) {
            throw new IllegalArgumentException("d20 value must be 1~20");
        }
        return diceValue + modifier;
    }

    // 합계가 목표치와 같아도 성공이다.
    public static boolean isSuccess(int total, int target) {
        return total >= target;
    }
    // 수업 Dice.java의 singleCubeRoll() / multipleRolls(n) 형태를 추가한다.
    public static int singleCubeRoll() {
        return roll(6);
    }

    public static int[] multipleRolls(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must not be negative");
        }
        int[] numbers = new int[n];
        for (int i = 0; i < n; i++) {
            numbers[i] = singleCubeRoll();
        }
        return numbers;
    }
}
