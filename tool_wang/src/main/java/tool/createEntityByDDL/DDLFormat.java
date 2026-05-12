package main.java.tool.createEntityByDDL;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class DDLFormat {

    // Format according to the DDL file
    // Return formatted SQL
    public static String formatAndWriteSQLFile(File sourceFile) {
        int indentLevel = 0;
        String line;
        StringBuffer str = new StringBuffer();
        StringBuffer formattedSQL = new StringBuffer();
        try (BufferedReader reader = new BufferedReader(new FileReader(sourceFile))) 
        {
            while ((line = reader.readLine())!= null) {
                str.setLength(0);
                line = line.trim()
                                 .toUpperCase()
                                 .replace("\"", "")
                                 .replace("\t", "")
                                 .replace("COLLATE USING_NLS_COMP", "");
                // CREATE TABLE ???
                if(isDDLStartKeyword(line)) {
                    formattedSQL.append((line.replace("(", "") + "\n"));
                    formattedSQL.append("(" + "\n");
                    continue;
                }
                if (line.startsWith("(")) {
                    line = line.substring(1);
                }
                if (line.startsWith(")")) {
                    formattedSQL.append(");" + "\n\n");
                    continue;
                }
                if (line.startsWith("//") 
                        || line.startsWith("/") 
                        || line.startsWith("--") 
                        || line.isEmpty() 
                        || line.equals(")") 
                        || line.equals(";") 
                        || line.equals(");")
                        || line.contains("PCTFREE")
                        || line.contains("NOCOMPRESS")
                        || line.contains("STORAGE")
                        || line.contains("PCTINCREASE")
                        || line.contains("BUFFER_POOL")
                        || line.contains("TABLESPACE")
                ) {
                    continue;
                }
                
                if (line.contains("COMMENT")) {
                    line = line.replaceAll("\\s+", " ").replaceAll(";", "");
                    formattedSQL.append(line + ";" + "\n");
                    continue;
                }
                
                if (line.contains("PRIMARY")) {
                    formattedSQL.append("    " + line.replace(",", ", ").replace(")", "").replace(";", "").replaceAll("\\s+", " ") + ")\n");
                    continue;
                }
                if (line.contains("NOT NULL")) {
                	String a = "a";
                }
                String[] attrArr = formateAttr(line).split(" ");
                indentLevel = 40 - 4 - attrArr[0].length();
                str.append("    " + attrArr[0] + generateIndent(indentLevel));
                for (int i = 1; i < attrArr.length; i++) {
                	if (attrArr[i].contains("NULL,") || attrArr[i].contains("NULL ,")) {
                		str.append(" " + attrArr[i].replace(",", ""));
                	} else {
                		str.append(" " + attrArr[i]);
                	}
                }
                if (!str.toString().contains("SYS_TANMATSU")) {
                	str.append(",");
                }
                formattedSQL.append(str.toString() + "\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return formattedSQL.toString();
    }

    public static boolean isDDLStartKeyword(String line) {
        String[] startKeywords = {
            "CREATE TABLE"
            , "ALTER TABLE"
            , "DROP TABLE"
            };
        for (String keyword : startKeywords) {
            if (line.startsWith(keyword)) {
                return true;
            }
        }
        return false;
    }


    public static String generateIndent(int indentLevel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < indentLevel; i++) {
            sb.append(' ');
        }
        return sb.toString();
    }
    
    public static String formateAttr(String line) {
        String lineBack = line;
        lineBack = lineBack.replaceAll("\\s+", " ")
                                         .replace("( ", "(")
                                         .replace(" (", "(")
                                         .replace(" )", ")")
                                         .replace(" ,", ",")
                                         .replace(", ", ",")
                                         .replace("),", ")")
                                         .toUpperCase()
                                         .trim();
        if (lineBack.indexOf(",") == 0) {
            lineBack = lineBack.substring(lineBack.indexOf(",") + 1);
        }
        return lineBack;
    }
}