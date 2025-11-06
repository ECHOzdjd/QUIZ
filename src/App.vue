<template>
  <div id="app">
    <!-- <h1 id="htitle">{{ message }}</h1> -->
    <!-- <user-view></user-view> -->
    <!-- <question-view></question-view> -->
    <router-view></router-view>
  </div>
</template>

<script>
// import QuestionView from './views/element/QuestionView.vue';
// import UserView from './views/UserView.vue';
export default {
  // components: { QuestionView },

  data() {
    return {
      message: "Hello Vue",
    };
  },
  methods: {

  },
};
</script>


<style>

</style>
