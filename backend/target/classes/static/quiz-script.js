/* global axios */
// DOM Elements
const startScreen = document.getElementById("start-screen");
const quizScreen = document.getElementById("quiz-screen");
const resultScreen = document.getElementById("result-screen");
const startButton = document.getElementById("start-btn");
const questionText = document.getElementById("question-text");
const answersContainer = document.getElementById("answers-container");
const currentQuestionSpan = document.getElementById("current-question");
const totalQuestionsSpan = document.getElementById("total-questions");
const scoreSpan = document.getElementById("score");
const finalScoreSpan = document.getElementById("final-score");
const maxScoreSpan = document.getElementById("max-score");
const resultMessage = document.getElementById("result-message");
const restartButton = document.getElementById("restart-btn");
const progressBar = document.getElementById("progress");

// API Configuration
const API_BASE_URL = "http://localhost:8080"; // 修改为你的后端地址

// 初始化为空数组，从后端获取题目
let quizQuestions = [];

// QUIZ STATE VARS
let currentQuestionIndex = 0;
let score = 0;
let answersDisabled = false;

// Event listeners
startButton.addEventListener("click", fetchQuestionsAndStart);
restartButton.addEventListener("click", restartQuiz);

// 从后端获取题目并开始测试
function fetchQuestionsAndStart() {
  const token = localStorage.getItem('token');
  if (!token) {
    alert('请先登录');
    window.location.href = 'login.html';
    return;
  }

  // 显示加载提示
  startButton.textContent = '加载中...';
  startButton.disabled = true;

  axios.get(`${API_BASE_URL}/getQuestion`, {
    headers: {
      'token': token
    },
    withCredentials: true
  })
  .then(function(response) {
    const res = response.data;
    if (res.code === 1 && Array.isArray(res.data)) {
      quizQuestions = res.data;
      
      // 检查是否有题目
      if (quizQuestions.length === 0) {
        alert('暂无可用题目');
        startButton.textContent = 'Start Quiz';
        startButton.disabled = false;
        return;
      }
      
      totalQuestionsSpan.textContent = quizQuestions.length;
      maxScoreSpan.textContent = quizQuestions.length;
      startQuiz();
    } else {
      alert(res.msg || '获取题目失败');
      startButton.textContent = 'Start Quiz';
      startButton.disabled = false;
    }
  })
  .catch(function(error) {
    console.error('获取题目失败:', error);
    if (error.response && error.response.status === 401) {
      alert('登录已过期，请重新登录');
      window.location.href = 'login.html';
    } else {
      alert('请求题目失败，请稍后重试');
    }
    startButton.textContent = 'Start Quiz';
    startButton.disabled = false;
  });
}

function startQuiz() {
  // reset vars
  currentQuestionIndex = 0;
  score = 0;
  scoreSpan.textContent = 0;

  // 重置按钮状态
  startButton.textContent = 'Start Quiz';
  startButton.disabled = false;

  startScreen.classList.remove("active");
  quizScreen.classList.add("active");

  showQuestion();
}

function showQuestion() {
  // reset state
  answersDisabled = false;
  const currentQuestion = quizQuestions[currentQuestionIndex];
  currentQuestionSpan.textContent = currentQuestionIndex + 1;
  
  const progressPercent = (currentQuestionIndex / quizQuestions.length) * 100;
  progressBar.style.width = progressPercent + "%";
  questionText.textContent = currentQuestion.question;
  answersContainer.innerHTML = "";

  currentQuestion.answers.forEach((answer) => {
    const button = document.createElement("button");
    button.textContent = answer.text;
    button.classList.add("answer-btn");

    // what is dataset? it's a property of the button element that allows you to store custom data
    button.dataset.correct = answer.correct;
    button.addEventListener("click", selectAnswer);
    answersContainer.appendChild(button);
  });
}

function selectAnswer(event) {
  // optimization check
  if (answersDisabled) return;
  answersDisabled = true;

  const selectedButton = event.target;
  const isCorrect = selectedButton.dataset.correct === "true";
  // Here Array.from() is used to convert the NodeList returned by answersContainer.children into an array, this is because the NodeList is not an array and we need to use the forEach method
  Array.from(answersContainer.children).forEach((button) => {
    if (button.dataset.correct === "true") {
      button.classList.add("correct");
    } else if (button === selectedButton) {
      button.classList.add("incorrect");
    }
  });

  if (isCorrect) {
    score++;
    scoreSpan.textContent = score;
  }

  setTimeout(() => {
    currentQuestionIndex++;
    // check if there are more questions or if the quiz is over
    if (currentQuestionIndex < quizQuestions.length) {
      showQuestion();
    } else {
      showResults();
    }
  }, 1000);
}

function showResults() {
  quizScreen.classList.remove("active");
  resultScreen.classList.add("active");

  finalScoreSpan.textContent = score;

  const percentage = (score / quizQuestions.length) * 100;

  if (percentage === 100) {
    resultMessage.textContent = "完美！你是天才！";
  } else if (percentage >= 80) {
    resultMessage.textContent = "做得很好！你知识渊博！";
  } else if (percentage >= 60) {
    resultMessage.textContent = "不错的努力！继续学习！";
  } else if (percentage >= 40) {
    resultMessage.textContent = "还不错！再试一次提高分数！";
  } else {
    resultMessage.textContent = "继续学习！你会进步的！";
  }
}

function restartQuiz() {
  resultScreen.classList.remove("active");
  
  // 重新获取题目并开始
  startScreen.classList.add("active");
  fetchQuestionsAndStart();
}

// 页面加载时检查登录状态
window.addEventListener("load", () => {
  const token = localStorage.getItem("token");
  if (!token) {
    // 可以选择自动跳转到登录页面，或者只在点击开始时检查
    // window.location.href = "login.html";
  }
});
