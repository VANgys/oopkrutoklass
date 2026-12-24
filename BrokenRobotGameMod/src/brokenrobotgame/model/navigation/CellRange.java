package brokenrobotgame.model.navigation;

/**
 * Допустимый диапазон ячеек
 */
public class CellRange
{
    // ------------------ Возможные значения ------------------
    private  int _min = 0;
    private  int _max = 0;

    /** Конструктор диапазона
     *
     * @param min - минимум
     * @param max - максимум
     */
    public CellRange(int min, int max){
        if(min < 0)     min = 0;
        if(max < min)   max = min;
        
        _min = min;
        _max = max;
    }

    /**
     * Получить минимум
     */
    public int min() {
        return _min;
    }

    /**
     * Получить максимум
     */
    public int max() {
        return _max;
    }

    /**
     * Получить размер диапазона
     */
    public int length() {
        return _max - _min + 1;
    }

    /** Проверка диапазона на корректность
     *
     * @param min - минимум
     * @param max - максимум
     * @return true если диапазон корректный, false если некорректный
     */
    public static boolean isValidRange(int min, int max) {
      return min >= 0 && max >= min;
    }

    // ------------------ Принадлежность диапазону ------------------

    /** Принадлежит ли значение диапазону
     *
     * @param val - значение
     * @return true - принадлежит, false - не принадлежит
     */
    public boolean contains(int val){
       return val >= _min && val <= _max;
    }
}