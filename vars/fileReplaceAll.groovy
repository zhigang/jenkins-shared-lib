/*
 * 替换文件中的所有指定子字符串
 * 示例：
 * fileReplaceAll('path/to/file.txt', 'oldValue', 'newValue')
 * @param fileName 文件路径
 * @param subStr 要替换的子字符串
 * @param replacement 替换后的字符串
 * @throws 如果文件不存在或无法读取，将抛出错误
 */
void call(String fileName, String subStr, String replacement) {
    echo "file: '${fileName}', sub string: '${subStr}', replace string: '${replacement}'"
    String text = readFile file: "$fileName"
    text = text.replaceAll("$subStr", "$replacement")
    writeFile file: "$fileName", text: text
}
