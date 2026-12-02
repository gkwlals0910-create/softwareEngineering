import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// 여러 StoryNode가 함께 사용하는 탐험 진행 상태.
public class GameState
{
    private int foodScore;
    private int cookingScore;
    private boolean hasRecipeBook;
    private final List<String> ingredients;

    public GameState()
    {
        ingredients = new ArrayList<>();
    }

    public void addIngredient(String ingredientName, int score)
    {
        if (ingredientName == null || ingredientName.trim().isEmpty() || score < 0)
        {
            throw new IllegalArgumentException("Invalid ingredient information");
        }
        ingredients.add(ingredientName);
        foodScore += score;
    }

    public List<String> getIngredients()
    {
        return Collections.unmodifiableList(ingredients);
    }

    public int getFoodScore() { return foodScore; }

    public void addCookingScore(int score) { cookingScore += score; }
    public int getCookingScore() { return cookingScore; }
    public int getTotalScore() { return foodScore + cookingScore; }

    public boolean hasRecipeBook() { return hasRecipeBook; }
    public void obtainRecipeBook() { hasRecipeBook = true; }
    public int getCookingModifier() { return hasRecipeBook ? 3 : 0; }
}
