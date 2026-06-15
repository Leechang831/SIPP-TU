package Environment.IO_Package;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Reader {
    private File file;
    private Scanner scanner;
    private IO_Manager io_manager;

    public Reader() { this.io_manager = IO_Manager.getInstance(); }

    public String getNextLine(){
        if(this.scanner != null && this.scanner.hasNextLine()){
            return this.scanner.nextLine();
        }
        return null;
    }

    /**
     * 跳过文件第一行
     * @param numOfLines
     */
    public void skipFirstLines(int numOfLines){
        for(int i = 0; i < numOfLines; i++){
            this.getNextLine();
        }
    }

    /**
     * 利用Scanner读取文件
     * @param filePath
     */
    public Enum_IO openFile(String filePath){

        //文件在使用
        if(this.scanner != null){
            return Enum_IO.CURRENT_FILE_STILL_OPEN;
        }

        this.file = new File(filePath);

        //文件不存在
        if(!this.file.isFile()){
            return Enum_IO.INVALID_PATH;
        }

        try{
            this.scanner = new Scanner(this.file);
            //scanner创建成功
            if(this.scanner != null) {
                //判断是否在表中
                if (this.io_manager.isOpen(this.file.getPath())) {
                    return Enum_IO.CURRENT_FILE_STILL_OPEN;
                }
                if (this.io_manager.addOpenPath(this.file.getPath())) {
                    return Enum_IO.OPENED;
                }
            }

        }catch (FileNotFoundException exception){
            exception.printStackTrace();
        }
        return Enum_IO.ERROR;
    }

    public Enum_IO closeFile() {

        if( this.scanner != null ){
            this.scanner.close();
            this.scanner = null;
        }

        if( this.file == null ){ return Enum_IO.CLOSED; }

        // removeOpenPath also returns true if the file isn't listed
        if (this.io_manager.removeOpenPath(this.file.getPath())){
            this.file = null;
            return Enum_IO.CLOSED;
        }

        return Enum_IO.ERROR;
    }
}
