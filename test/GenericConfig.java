package test;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

public class GenericConfig implements Config{

    private String fileName;
    private List<ParallelAgent> agents;

    @Override
    public void create(){
        BufferedReader reader;
        try {
            reader = new BufferedReader(new FileReader(fileName));

            List<String> lines = new LinkedList<>();
            String line;

            while((line = reader.readLine()) != null){
                lines.add(line);
            }

            if(lines.size() % 3 == 0){
                Iterator<String> iterator = lines.iterator();
                while(iterator.hasNext()){

                    String className = iterator.next();
                    String toSub = iterator.next();
                    String toPub = iterator.next();

                    Class<?> clazz = Class.forName(className);
                    Constructor<?> ctor = clazz.getConstructor(String[].class, String[].class);
                    Object myAgent = ctor.newInstance(toSub.split(","), toPub.split(","));
                    ParallelAgent pa = new ParallelAgent((Agent) myAgent);
                    agents.add(pa);
                }
            }

            reader.close();
        } catch (FileNotFoundException e) {} catch(IOException e){} catch(ClassNotFoundException e){}
        catch(NoSuchMethodException e){} catch(IllegalAccessException e){} catch(InstantiationException e){}
         catch(InvocationTargetException e){}
    }

    @Override
    public String getName(){
        return fileName;
    }

    @Override
    public int getVersion(){
        return 0;
    }

    @Override
    public void close(){
        for(ParallelAgent pa : agents){
            pa.close();
        }
    }

    public void setConfFile(String fileName){
        this.fileName = fileName;
        agents = new LinkedList<>();
    }

}