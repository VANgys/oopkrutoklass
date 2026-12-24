package brokenrobotgame.model.navigation;

import java.util.HashMap;

/**
 * Позиция ячейки 
 */
public class CellPosition
{
    /**
     * Диапазон возможных значений для позиций по горизонтали
     */
    private static CellRange _horizontalRange = new CellRange(0, 0);

    /**
     * Диапазон возможных значений для позиций по вертикали
     */
    private static CellRange _verticalRange = new CellRange(0, 0);

    /** Установить диапазон по горизонтали
     *
     * @param min - минимум диапазона
     * @param max - максимум диапазона
     */
    public static void setHorizontalRange(int min, int max){
        if(CellRange.isValidRange(min, max))
        { _horizontalRange = new CellRange(min, max); }
    }

    /**
     * Получить диапазон по горизонтали
     */
    public static CellRange horizontalRange(){
      return _horizontalRange;
    }

    /** Установить диапазон по вертикали
     *
     * @param min - минимум диапазона
     * @param max - максимум диапазона
     */
    public static void setVerticalRange(int min, int max){
        if(CellRange.isValidRange(min, max))
        { _verticalRange = new CellRange(min, max); }
    }

    /**
     * Получить диапазон по вертикали
     */
    public static CellRange verticalRange(){
        return _verticalRange;
    }
    
    // ------------------ Позиция внутри диапазона ---------------------

    /**
     * Строка
     */
    private final int _row; // = _verticalRange.min();

    /**
     * Столбец
     */
    private final int _column; // = _horizontalRange.min();

    /** Конструктор позиции ячейки
     *
     * @param row - строка
     * @param col - столбец
     * @throws IllegalArgumentException если строка или столбец вне допустимого диапазона
     */
    public CellPosition(int row, int col)
    {
        if(!isValid(row, col)) {
            throw new IllegalArgumentException("Строка или столбец ячейки вне диапазона");
        }

        _row = row;
        _column = col;
    }

    /** Получить строку позиции
     *
     * @return номер строки
     * @throws RuntimeException если позиция клетки некорректна
     */
    public int row(){
        if(!isValid()) {
            throw new RuntimeException("Некорректная позиция ячейки");
        }

        return _row;
    }

    /** Получить столбец позиции
     *
     * @return номер столбца
     * @throws RuntimeException если позиция клетки некорректна
     */
    public int column(){
        if(!isValid()) {
            throw new RuntimeException("Некорректная позиция ячейки");
        }

        return _column;
    }

    /** Проверяет, является ли позиция корректной
     *
     * @return true - позиция валидна, false - нет
     */
    // (Позиция может стать невалидной, если изменились диапазоны допустимых значений)
    public boolean isValid(){
        return isValid(_row, _column);
    }

    /** Проверяет, является ли позиция с заданными столбцом и строкой корректной (попадает ли в допустимый диапазон)
     *
     * @param row - строка
     * @param col - столбец
     * @return true - позиция валидна, false - нет
     */
    public static boolean isValid(int row, int col){
        return _horizontalRange.contains(col) && _verticalRange.contains(row);
   }

    /** Создание копии позиции
     *
     * @return копия позиции
     */
    @Override
    public CellPosition clone(){
        return new CellPosition(_row, _column);
    }
    
    // ------------------ Порождение и проверка смежных позиций ---------------------

    /** Создание новой позиции на основе текущей в заданном направлении
     *
     * @param direct - направление для новой позиции
     * @return созданная позиция
     */
    public CellPosition next(Direction direct) {
        int[] newPos = calcNewPosition(_row, _column, direct);
        return new CellPosition(newPos[0], newPos[1]);
    }

    /** Проверяет, возможно ли создание новой позиции в заданном направлении
     *
     * @param direct - направление для создания новой позиции
     * @return true - создание возможно, false - нет
     */
    public boolean hasNext(Direction direct){
        int[] newPos = calcNewPosition(_row, _column, direct);
        return isValid(newPos[0], newPos[1]);
    }

    /** Высчитывает координаты новой позиции в заданном направлении
     *
     * @param row - текущая строка
     * @param col - текущий столбец
     * @param direct - направление для новой позиции
     * @return массив: индекс строки и индекс столбца новой позиции
     */
    private int[] calcNewPosition(int row, int col, Direction direct){
        
        // Таблица смещения для различных направлений: (горизонталь, вертикаль)
        HashMap<Direction, int [] > offset=  new  HashMap<Direction, int [] >();
        
        offset.put(Direction.north(),   new int []{ 0, -1} );
        offset.put(Direction.south(),   new int []{ 0,  1} );
        offset.put(Direction.east(),    new int []{ 1,  0} );
        offset.put(Direction.west(),    new int []{-1,  0} );
        
        int[] newPos = new int[2];
        
        newPos[0] = _row + offset.get(direct)[1];
        newPos[1] = _column + offset.get(direct)[0];
        
        return newPos;
    }
    
    // ------------------ Сравнение позиций ---------------------

    /** Эквивалентность двух позиций
     *
     * @param other - вторая позиция (другой объект)
     * @return true - эквивалентны, false - нет
     */
    @Override
    public boolean equals(Object other){

        if(!isValid()) {
            throw new IllegalArgumentException("Строка или столбец текущей позиции вне диапазона");
        }

        if(other instanceof CellPosition) {
            // Типы совместимы, можно провести преобразование
            CellPosition otherPosition = (CellPosition)other;
            // Возвращаем результат сравнения углов
            return _row == otherPosition._row && _column == otherPosition._column;
        }
        
        return false;
    }
}
