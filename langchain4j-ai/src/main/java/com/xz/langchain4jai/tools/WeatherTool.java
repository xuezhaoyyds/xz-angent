package com.xz.langchain4jai.tools;

import com.xz.langchain4jai.enet.WeatherDetail;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class WeatherTool {
    @Tool("当用户问你天气的时候就去调用这个百度天气接口，你自己在用户的回答中找到具体的城市,如果查不到就自己去网上查一下")
    public WeatherDetail getWeather(@P("城市名称") String cityName) throws IOException {

        //可以去调用接口

        return new WeatherDetail(cityName, null, null);
    }
}

