<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>

# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/f967d5b5-c73a-4d3e-871a-0aa340163aad

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device

## 앱 구성도
1. 나이, 연령대, 스타일 작성
<img width="285" height="600" alt="Image" src="https://github.com/user-attachments/assets/273ac98a-7604-4ede-8eaa-0e916b2a75da" />

2. 코디 찾기
<img width="285" height="600" alt="Image" src="https://github.com/user-attachments/assets/4fe88c2b-eee9-405f-abb5-d2eae771d8b6" />

3. 코디 추천
<img width="285" height="600" alt="Image" src="https://github.com/user-attachments/assets/e214a394-ed06-4d63-bc0b-62ac9695ccf8" />

4. 스타일 보관소(현재 소유중인 옷 등록)
<img width="285" height="600" alt="Image" src="https://github.com/user-attachments/assets/4ebe3e9b-8228-4c53-8dc5-469ec1b17657" />
