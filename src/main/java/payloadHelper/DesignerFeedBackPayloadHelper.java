package payloadHelper;
import services.DesignerFeedBackService;

public class DesignerFeedBackPayloadHelper {
    public  String getFeedbackPayloadSet1(String userId, String dp_id) {
        return "{\n" +
                "    \"type\": 2,\n" +
                "    \"source\": 2,\n" +
                "    \"user_id\": \"" + userId + "\",\n" +
                "    \"dp_id\": \"" + dp_id + "\",\n" +
                "    \"page\": 1,\n" +
                "    \"feedback\": [\n" +
                "        {\n" +
                "            \"questionID\": \"19\",\n" +
                "            \"question\": \"Are you able to address the customer requirement in the designs using Spacecraft?\",\n" +
                "            \"answer\": 10,\n" +
                "            \"description\": null,\n" +
                "            \"attributes\": {\n" +
                "                \"type\": \"range\",\n" +
                "                \"value\": [1, 10]\n" +
                "            },\n" +
                "            \"mandatory\": true,\n" +
                "            \"childQuestions\": []\n" +
                "        }\n" +
                "    ]\n" +
                "}";
    }
    public  String getFeedbackPayloadSet2(String userId, String dpId) {
        return "{\n" +
                "    \"type\": 2,\n" +
                "    \"source\": 2,\n" +
                "    \"user_id\": \"" + userId + "\",\n" +
                "    \"dp_id\": \"" + dpId + "\",\n" +
                "    \"page\": 2,\n" +
                "    \"feedback\": [\n" +
                "        {\n" +
                "            \"questionID\": \"24\",\n" +
                "            \"question\": \"Were the requirements captured by the Welcome/Sales team clear?\",\n" +
                "            \"answer\": null,\n" +
                "            \"description\": null,\n" +
                "            \"attributes\": {},\n" +
                "            \"mandatory\": false,\n" +
                "            \"childQuestions\": [\n" +
                "                {\n" +
                "                    \"questionID\": \"25\",\n" +
                "                    \"ansID\": null,\n" +
                "                    \"question\": \"Did you receive an approved Floor Plan?\",\n" +
                "                    \"answer\": \"Yes\",\n" +
                "                    \"mandatory\": true,\n" +
                "                    \"attributes\": {\n" +
                "                        \"type\": \"radio\",\n" +
                "                        \"value\": {\n" +
                "                            \"Yes\": {},\n" +
                "                            \"No\": {\n" +
                "                                \"type\": \"text\",\n" +
                "                                \"placeholder\": \"Please provide us more information\"\n" +
                "                            }\n" +
                "                        }\n" +
                "                    },\n" +
                "                    \"description\": null\n" +
                "                },\n" +
                "                {\n" +
                "                    \"questionID\": \"26\",\n" +
                "                    \"ansID\": null,\n" +
                "                    \"question\": \"Did you receive the budget details of the customer?\",\n" +
                "                    \"answer\": \"Yes\",\n" +
                "                    \"mandatory\": true,\n" +
                "                    \"attributes\": {\n" +
                "                        \"type\": \"radio\",\n" +
                "                        \"value\": {\n" +
                "                            \"Yes\": {},\n" +
                "                            \"No\": {\n" +
                "                                \"type\": \"text\",\n" +
                "                                \"placeholder\": \"Please provide us more information\"\n" +
                "                            }\n" +
                "                        }\n" +
                "                    },\n" +
                "                    \"description\": null\n" +
                "                },\n" +
                "                {\n" +
                "                    \"questionID\": \"27\",\n" +
                "                    \"ansID\": null,\n" +
                "                    \"question\": \"Did you receive the basic room/ product design requirements?\",\n" +
                "                    \"answer\": \"Yes\",\n" +
                "                    \"mandatory\": true,\n" +
                "                    \"attributes\": {\n" +
                "                        \"type\": \"radio\",\n" +
                "                        \"value\": {\n" +
                "                            \"Yes\": {},\n" +
                "                            \"No\": {\n" +
                "                                \"type\": \"text\",\n" +
                "                                \"placeholder\": \"Please provide us more information\"\n" +
                "                            }\n" +
                "                        }\n" +
                "                    },\n" +
                "                    \"description\": null\n" +
                "                }\n" +
                "            ]\n" +
                "        }\n" +
                "    ]\n" +
                "}";
    }
    public  String getFeedbackPayloadSet3(String userId, String dpId) {
        return "{\n" +
                "    \"type\": 2,\n" +
                "    \"source\": 2,\n" +
                "    \"user_id\": \"" + userId + "\",\n" +
                "    \"dp_id\": \"" + dpId + "\",\n" +
                "    \"page\": 3,\n" +
                "    \"feedback\": [\n" +
                "        {\n" +
                "            \"questionID\": \"30\",\n" +
                "            \"ansID\": null,\n" +
                "            \"question\": \"According to you, What is the agenda of the next meeting with the customer?\",\n" +
                "            \"answer\": \"Others\",\n" +
                "            \"mandatory\": true,\n" +
                "            \"attributes\": {\n" +
                "                \"type\": \"option\",\n" +
                "                \"value\": [\n" +
                "                    \"Need to follow-up for 2nd meeting\",\n" +
                "                    \"Further Design Discussion\",\n" +
                "                    \"Cost Optimisation\",\n" +
                "                    \"Discount Negotiation\",\n" +
                "                    \"Need Quote Comparison\",\n" +
                "                    \"The customer requires a finished site visit.\",\n" +
                "                    \"The HomeLane team needs to visit the customer site.\",\n" +
                "                    \"The customer would like to visit the showroom\",\n" +
                "                    \"The customer is ready to make a 10% payment.\",\n" +
                "                    \"Others\"\n" +
                "                ],\n" +
                "                \"mutiple\": true\n" +
                "            },\n" +
                "            \"description\": \"great\",\n" +
                "            \"descriptionRequired\": true\n" +
                "        }\n" +
                "    ]\n" +
                "}";
    }
    public  String getFeedbackStatusPayload(String userId, String dpId) {
        return "{\n" +
                "    \"user_id\": \"" + userId + "\",\n" +
                "    \"dp_id\": \"" + dpId + "\"\n" +
                "}";
    }

}
